package com.example.hotelbooking.payment.processor;

import java.math.BigDecimal;
import java.util.UUID;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.example.hotelbooking.payment.model.PaymentMethod;

@Configuration
public class MockPaymentProcessors {

	@Bean
	public PaymentProcessor card() {
		return new MockProcessor(PaymentMethod.CARD);
	}

	@Bean
	public PaymentProcessor upi() {
		return new MockProcessor(PaymentMethod.UPI);
	}

	@Bean
	public PaymentProcessor wallet() {
		return new MockProcessor(PaymentMethod.WALLET);
	}

	public record MockProcessor(PaymentMethod method) implements PaymentProcessor {

		@Override
		public Charge charge(BigDecimal amount) {
			return new Charge(true, method.name().toLowerCase() + "-" + UUID.randomUUID());
		}

		@Override
		public String refund(String chargeReference, BigDecimal amount) {
			return "refund-" + UUID.randomUUID();
		}

	}

}
