package com.example.hotelbooking.payment;

import java.math.BigDecimal;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.example.hotelbooking.booking.refund.RefundIssuer;
import com.example.hotelbooking.common.error.InvalidStateException;
import com.example.hotelbooking.payment.model.Payment;
import com.example.hotelbooking.payment.processor.ProcessorRegistry;
import com.example.hotelbooking.payment.repository.PaymentRepository;

@Service
public class RefundService implements RefundIssuer {

	private final PaymentRepository payments;
	private final ProcessorRegistry processors;

	public RefundService(PaymentRepository payments, ProcessorRegistry processors) {
		this.payments = payments;
		this.processors = processors;
	}

	@Override
	public void refund(UUID bookingId, BigDecimal amount) {
		Payment payment = payments.findSucceededByBookingId(bookingId)
			.orElseThrow(() -> new InvalidStateException("No successful payment to refund"));
		refund(payment, amount);
	}

	public void refund(Payment payment, BigDecimal amount) {
		String reference = processors.forMethod(payment.getMethod()).refund(payment.getChargeReference(), amount);
		payment.markRefunded(amount, reference);
		payments.save(payment);
	}

}
