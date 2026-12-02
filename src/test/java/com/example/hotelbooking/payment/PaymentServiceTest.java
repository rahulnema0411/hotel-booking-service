package com.example.hotelbooking.payment;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.example.hotelbooking.booking.AvailabilityService;
import com.example.hotelbooking.booking.BookingService;
import com.example.hotelbooking.booking.model.Booking;
import com.example.hotelbooking.booking.refund.RefundPolicy;
import com.example.hotelbooking.booking.repository.BookingRepository;
import com.example.hotelbooking.booking.repository.DatabaseBookingRepository;
import com.example.hotelbooking.common.DateRange;
import com.example.hotelbooking.common.error.InvalidInputException;
import com.example.hotelbooking.common.error.InvalidStateException;
import com.example.hotelbooking.payment.PaymentService.Receipt;
import com.example.hotelbooking.payment.model.Payment;
import com.example.hotelbooking.payment.model.PaymentMethod;
import com.example.hotelbooking.payment.processor.MockPaymentProcessors.MockProcessor;
import com.example.hotelbooking.payment.processor.PaymentProcessor;
import com.example.hotelbooking.payment.processor.ProcessorRegistry;
import com.example.hotelbooking.payment.repository.DatabasePaymentRepository;
import com.example.hotelbooking.payment.repository.PaymentRepository;
import com.example.hotelbooking.property.model.Property;
import com.example.hotelbooking.property.model.RoomType;
import com.example.hotelbooking.property.repository.DatabasePropertyRepository;
import com.example.hotelbooking.property.repository.PropertyRepository;

class PaymentServiceTest {

	private static final LocalDate TODAY = LocalDate.of(2026, 12, 1);

	private final PropertyRepository properties = new DatabasePropertyRepository();
	private final BookingRepository bookings = new DatabaseBookingRepository();
	private final PaymentRepository payments = new DatabasePaymentRepository();
	private final CancellingWalletProcessor cancellingWallet = new CancellingWalletProcessor();
	private final RecordingUpiProcessor upi = new RecordingUpiProcessor();
	private final ProcessorRegistry processors = new ProcessorRegistry(
			List.<PaymentProcessor>of(upi, new DecliningCardProcessor(), cancellingWallet));
	private final RefundService refundService = new RefundService(payments, processors);
	private final BookingService bookingService = new BookingService(properties, bookings,
			new AvailabilityService(bookings), RefundPolicy.fullRefundBeforeCheckIn(), refundService,
			Clock.fixed(TODAY.atStartOfDay().toInstant(ZoneOffset.UTC), ZoneOffset.UTC));
	private final PaymentService paymentService = new PaymentService(bookingService, payments, refundService,
			processors);
	private Booking booking;

	@BeforeEach
	void setUp() {
		RoomType room = new RoomType(UUID.randomUUID(), "Deluxe", 2, 1, new BigDecimal("1000"));
		properties.save(new Property(UUID.randomUUID(), UUID.randomUUID(), "Sea Breeze", "Goa", "Calangute", 4,
				Set.of(), List.of(room)));
		booking = bookingService.book(room.id(), "Asha", new DateRange(TODAY.plusDays(9), TODAY.plusDays(11)), 2);
		cancellingWallet.bookingService = bookingService;
	}

	@Test
	void successfulPaymentConfirmsBooking() {
		Receipt payment = paymentService.pay(booking.getId(), PaymentMethod.UPI);

		assertThat(payment.successful()).isTrue();
		assertThat(payment.bookingStatus()).isEqualTo(Booking.Status.CONFIRMED);
	}

	@Test
	void successfulPaymentIsRecordedWithProcessorReference() {
		Receipt receipt = paymentService.pay(booking.getId(), PaymentMethod.UPI);

		Payment payment = payments.findSucceededByBookingId(booking.getId()).orElseThrow();
		assertThat(payment.getId()).isEqualTo(receipt.paymentId());
		assertThat(payment.getChargeReference()).isEqualTo(receipt.reference()).startsWith("upi-");
		assertThat(payment.getAmount()).isEqualByComparingTo("2000");
	}

	@Test
	void failedPaymentKeepsBookingAwaitingPayment() {
		Receipt payment = paymentService.pay(booking.getId(), PaymentMethod.CARD);

		assertThat(payment.successful()).isFalse();
		assertThat(payment.bookingStatus()).isEqualTo(Booking.Status.PENDING_PAYMENT);
		assertThat(payments.findSucceededByBookingId(booking.getId())).isEmpty();
	}

	@Test
	void cannotPayConfirmedBookingAgain() {
		paymentService.pay(booking.getId(), PaymentMethod.UPI);

		assertThatExceptionOfType(InvalidStateException.class)
			.isThrownBy(() -> paymentService.pay(booking.getId(), PaymentMethod.UPI));
	}

	@Test
	void cannotPayCancelledBooking() {
		bookingService.cancel(booking.getId());

		assertThatExceptionOfType(InvalidStateException.class)
			.isThrownBy(() -> paymentService.pay(booking.getId(), PaymentMethod.UPI));
	}

	@Test
	void cancellingPaidBookingRefundsThroughProcessor() {
		Receipt receipt = paymentService.pay(booking.getId(), PaymentMethod.UPI);
		Payment payment = payments.findSucceededByBookingId(booking.getId()).orElseThrow();

		bookingService.cancel(booking.getId());

		assertThat(payment.getStatus()).isEqualTo(Payment.Status.REFUNDED);
		assertThat(payment.getRefundedAmount()).isEqualByComparingTo("2000");
		assertThat(payment.getRefundReference()).startsWith("refund-");
		assertThat(upi.refundedCharges).containsExactly(receipt.reference());
	}

	@Test
	void chargeIsRefundedWhenBookingCancelledDuringPayment() {
		assertThatExceptionOfType(InvalidStateException.class)
			.isThrownBy(() -> paymentService.pay(booking.getId(), PaymentMethod.WALLET));

		assertThat(cancellingWallet.refundedCharges).containsExactly("wallet-charge");
		assertThat(bookingService.find(booking.getId()).getStatus()).isEqualTo(Booking.Status.CANCELLED);
	}

	@Test
	void rejectsUnsupportedMethod() {
		ProcessorRegistry upiOnly = new ProcessorRegistry(List.<PaymentProcessor>of(upi));

		assertThatExceptionOfType(InvalidInputException.class).isThrownBy(() -> upiOnly.forMethod(PaymentMethod.CARD));
	}

	private static class RecordingUpiProcessor implements PaymentProcessor {

		private final MockProcessor mock = new MockProcessor(PaymentMethod.UPI);
		private final List<String> refundedCharges = new ArrayList<>();

		@Override
		public PaymentMethod method() {
			return mock.method();
		}

		@Override
		public Charge charge(BigDecimal amount) {
			return mock.charge(amount);
		}

		@Override
		public String refund(String chargeReference, BigDecimal amount) {
			refundedCharges.add(chargeReference);
			return mock.refund(chargeReference, amount);
		}

	}

	private static class DecliningCardProcessor implements PaymentProcessor {

		@Override
		public PaymentMethod method() {
			return PaymentMethod.CARD;
		}

		@Override
		public Charge charge(BigDecimal amount) {
			return new Charge(false, "declined");
		}

		@Override
		public String refund(String chargeReference, BigDecimal amount) {
			throw new UnsupportedOperationException();
		}

	}

	private class CancellingWalletProcessor implements PaymentProcessor {

		private final List<String> refundedCharges = new ArrayList<>();
		private BookingService bookingService;

		@Override
		public PaymentMethod method() {
			return PaymentMethod.WALLET;
		}

		@Override
		public Charge charge(BigDecimal amount) {
			bookingService.cancel(booking.getId());
			return new Charge(true, "wallet-charge");
		}

		@Override
		public String refund(String chargeReference, BigDecimal amount) {
			refundedCharges.add(chargeReference);
			return "wallet-refund";
		}

	}

}
