package com.example.hotelbooking.payment.model;

import java.math.BigDecimal;
import java.util.UUID;

import com.example.hotelbooking.common.error.InvalidStateException;
import com.example.hotelbooking.payment.processor.PaymentProcessor.Charge;

public class Payment {

	public enum Status {
		SUCCEEDED, FAILED, REFUNDED
	}

	private final UUID id;
	private final UUID bookingId;
	private final PaymentMethod method;
	private final BigDecimal amount;
	private final String chargeReference;
	private Status status;
	private BigDecimal refundedAmount;
	private String refundReference;

	public Payment(UUID bookingId, PaymentMethod method, BigDecimal amount, Charge charge) {
		this.id = UUID.randomUUID();
		this.bookingId = bookingId;
		this.method = method;
		this.amount = amount;
		this.chargeReference = charge.reference();
		this.status = charge.successful() ? Status.SUCCEEDED : Status.FAILED;
	}

	public void markRefunded(BigDecimal amount, String reference) {
		if (status != Status.SUCCEEDED) {
			throw new InvalidStateException("Payment is " + status);
		}
		this.status = Status.REFUNDED;
		this.refundedAmount = amount;
		this.refundReference = reference;
	}

	public boolean isSuccessful() {
		return status == Status.SUCCEEDED;
	}

	public UUID getId() {
		return id;
	}

	public UUID getBookingId() {
		return bookingId;
	}

	public PaymentMethod getMethod() {
		return method;
	}

	public BigDecimal getAmount() {
		return amount;
	}

	public String getChargeReference() {
		return chargeReference;
	}

	public Status getStatus() {
		return status;
	}

	public BigDecimal getRefundedAmount() {
		return refundedAmount;
	}

	public String getRefundReference() {
		return refundReference;
	}

}
