package com.example.hotelbooking.payment.processor;

import java.math.BigDecimal;
import java.util.UUID;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.example.hotelbooking.payment.processor.PaymentProcessor.Method;

@Configuration
public class MockPaymentProcessors {

	@Bean
	public PaymentProcessor card() {
		return new MockProcessor(Method.CARD);
	}

	@Bean
	public PaymentProcessor upi() {
		return new MockProcessor(Method.UPI);
	}

	@Bean
	public PaymentProcessor wallet() {
		return new MockProcessor(Method.WALLET);
	}

	public record MockProcessor(Method method) implements PaymentProcessor {

		@Override
		public Charge charge(BigDecimal amount) {
			return new Charge(true, method.name().toLowerCase() + "-" + UUID.randomUUID());
		}

	}

}
