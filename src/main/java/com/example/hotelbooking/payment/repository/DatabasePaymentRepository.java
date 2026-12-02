package com.example.hotelbooking.payment.repository;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Repository;

import com.example.hotelbooking.payment.model.Payment;

@Repository
public class DatabasePaymentRepository implements PaymentRepository {

	private final Map<UUID, Payment> payments = new ConcurrentHashMap<>();

	@Override
	public Payment save(Payment payment) {
		payments.put(payment.getId(), payment);
		return payment;
	}

	@Override
	public Optional<Payment> findSucceededByBookingId(UUID bookingId) {
		return payments.values().stream()
			.filter(payment -> payment.getBookingId().equals(bookingId) && payment.isSuccessful())
			.findFirst();
	}

}
