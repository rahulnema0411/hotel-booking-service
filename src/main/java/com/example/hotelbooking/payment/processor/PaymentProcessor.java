package com.example.hotelbooking.payment.processor;

import java.math.BigDecimal;

import com.example.hotelbooking.payment.model.PaymentMethod;

public interface PaymentProcessor {

	record Charge(boolean successful, String reference) {
	}

	PaymentMethod method();

	Charge charge(BigDecimal amount);

	String refund(String chargeReference, BigDecimal amount);

}
