package com.example.hotelbooking.payment;

import java.util.UUID;

import org.springframework.stereotype.Service;

import com.example.hotelbooking.booking.BookingService;
import com.example.hotelbooking.booking.model.Booking;
import com.example.hotelbooking.common.error.InvalidStateException;
import com.example.hotelbooking.payment.model.Payment;
import com.example.hotelbooking.payment.model.PaymentMethod;
import com.example.hotelbooking.payment.processor.PaymentProcessor;
import com.example.hotelbooking.payment.processor.ProcessorRegistry;
import com.example.hotelbooking.payment.repository.PaymentRepository;

@Service
public class PaymentService {

	public record Receipt(UUID paymentId, UUID bookingId, PaymentMethod method, boolean successful, String reference,
			Booking.Status bookingStatus) {
	}

	private final BookingService bookingService;
	private final PaymentRepository payments;
	private final RefundService refundService;
	private final ProcessorRegistry processors;

	public PaymentService(BookingService bookingService, PaymentRepository payments, RefundService refundService,
			ProcessorRegistry processors) {
		this.bookingService = bookingService;
		this.payments = payments;
		this.refundService = refundService;
		this.processors = processors;
	}

	public Receipt pay(UUID bookingId, PaymentMethod method) {
		PaymentProcessor processor = processors.forMethod(method);
		Booking booking = bookingService.requirePendingPayment(bookingId);
		Payment payment = payments.save(
				new Payment(bookingId, method, booking.getAmount(), processor.charge(booking.getAmount())));
		if (payment.isSuccessful()) {
			booking = confirmOrRefund(payment);
		}
		return new Receipt(payment.getId(), bookingId, method, payment.isSuccessful(),
				payment.getChargeReference(), booking.getStatus());
	}

	private Booking confirmOrRefund(Payment payment) {
		try {
			return bookingService.confirmPayment(payment.getBookingId());
		}
		catch (InvalidStateException exception) {
			refundService.refund(payment, payment.getAmount());
			throw exception;
		}
	}

}
