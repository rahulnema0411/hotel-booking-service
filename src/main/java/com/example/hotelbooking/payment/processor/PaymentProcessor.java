package com.example.hotelbooking.payment.processor;

import java.math.BigDecimal;

public interface PaymentProcessor {

	enum Method {
		CARD, UPI, WALLET
	}

	record Charge(boolean successful, String reference) {
	}

	Method method();

	Charge charge(BigDecimal amount);

}
