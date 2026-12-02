package com.example.hotelbooking.payment;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalStateException;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.example.hotelbooking.DateRange;
import com.example.hotelbooking.booking.AvailabilityService;
import com.example.hotelbooking.booking.BookingService;
import com.example.hotelbooking.booking.model.Booking;
import com.example.hotelbooking.booking.model.RefundPolicy;
import com.example.hotelbooking.booking.repository.BookingRepository;
import com.example.hotelbooking.booking.repository.DatabaseBookingRepository;
import com.example.hotelbooking.payment.PaymentService.Receipt;
import com.example.hotelbooking.payment.processor.MockPaymentProcessors.MockProcessor;
import com.example.hotelbooking.payment.processor.PaymentProcessor;
import com.example.hotelbooking.payment.processor.PaymentProcessor.Method;
import com.example.hotelbooking.property.model.Property;
import com.example.hotelbooking.property.model.Property.RoomType;
import com.example.hotelbooking.property.repository.DatabasePropertyRepository;
import com.example.hotelbooking.property.repository.PropertyRepository;

class PaymentServiceTest {

	private final PropertyRepository properties = new DatabasePropertyRepository();
	private final BookingRepository bookings = new DatabaseBookingRepository();
	private final BookingService bookingService = new BookingService(properties, bookings,
			new AvailabilityService(bookings), RefundPolicy.fullRefundBeforeCheckIn(), Clock.systemUTC());
	private final PaymentService paymentService = new PaymentService(bookings,
			List.of(new MockProcessor(Method.UPI), new DecliningCardProcessor()));
	private Booking booking;

	@BeforeEach
	void setUp() {
		RoomType room = new RoomType(UUID.randomUUID(), "Deluxe", 2, 1, new BigDecimal("1000"));
		properties.save(new Property(UUID.randomUUID(), UUID.randomUUID(), "Sea Breeze", "Goa", "Calangute", 4,
				Set.of(), List.of(room)));
		booking = bookingService.book(room.id(), "Asha",
				new DateRange(LocalDate.of(2026, 12, 10), LocalDate.of(2026, 12, 12)), 2);
	}

	@Test
	void successfulPaymentConfirmsBooking() {
		Receipt payment = paymentService.pay(booking.getId(), Method.UPI);

		assertThat(payment.successful()).isTrue();
		assertThat(payment.bookingStatus()).isEqualTo(Booking.Status.CONFIRMED);
	}

	@Test
	void failedPaymentKeepsBookingAwaitingPayment() {
		Receipt payment = paymentService.pay(booking.getId(), Method.CARD);

		assertThat(payment.successful()).isFalse();
		assertThat(payment.bookingStatus()).isEqualTo(Booking.Status.PENDING_PAYMENT);
	}

	@Test
	void cannotPayConfirmedBookingAgain() {
		paymentService.pay(booking.getId(), Method.UPI);

		assertThatIllegalStateException().isThrownBy(() -> paymentService.pay(booking.getId(), Method.UPI));
	}

	@Test
	void cannotPayCancelledBooking() {
		bookingService.cancel(booking.getId());

		assertThatIllegalStateException().isThrownBy(() -> paymentService.pay(booking.getId(), Method.UPI));
	}

	private static class DecliningCardProcessor implements PaymentProcessor {

		@Override
		public Method method() {
			return Method.CARD;
		}

		@Override
		public Charge charge(BigDecimal amount) {
			return new Charge(false, "declined");
		}

	}

}
