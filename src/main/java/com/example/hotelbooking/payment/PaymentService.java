package com.example.hotelbooking.payment;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.example.hotelbooking.booking.model.Booking;
import com.example.hotelbooking.booking.repository.BookingRepository;
import com.example.hotelbooking.payment.processor.PaymentProcessor;
import com.example.hotelbooking.payment.processor.PaymentProcessor.Charge;
import com.example.hotelbooking.payment.processor.PaymentProcessor.Method;

@Service
public class PaymentService {

	public record Receipt(UUID bookingId, Method method, boolean successful, String reference,
			Booking.Status bookingStatus) {
	}

	private final BookingRepository bookings;
	private final Map<Method, PaymentProcessor> processors = new EnumMap<>(Method.class);

	public PaymentService(BookingRepository bookings, List<PaymentProcessor> processors) {
		this.bookings = bookings;
		processors.forEach(processor -> this.processors.put(processor.method(), processor));
	}

	public Receipt pay(UUID bookingId, Method method) {
		PaymentProcessor processor = processors.get(method);
		if (processor == null) {
			throw new IllegalArgumentException("Unsupported payment method " + method);
		}
		Booking booking = bookings.findById(bookingId).orElseThrow();
		synchronized (booking) {
			booking.requirePendingPayment();
			Charge charge = processor.charge(booking.getAmount());
			if (charge.successful()) {
				booking.confirm();
				bookings.save(booking);
			}
			return new Receipt(bookingId, method, charge.successful(), charge.reference(), booking.getStatus());
		}
	}

}
