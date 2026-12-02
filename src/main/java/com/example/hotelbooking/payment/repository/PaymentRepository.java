package com.example.hotelbooking.payment.repository;

import java.util.Optional;
import java.util.UUID;

import com.example.hotelbooking.payment.model.Payment;

public interface PaymentRepository {

	Payment save(Payment payment);

	Optional<Payment> findSucceededByBookingId(UUID bookingId);

}
