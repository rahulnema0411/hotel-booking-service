package com.example.hotelbooking.booking.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import com.example.hotelbooking.common.DateRange;
import com.example.hotelbooking.common.error.InvalidStateException;

public class Booking {

	public enum Status {
		PENDING_PAYMENT, CONFIRMED, CANCELLED
	}

	private final UUID id;
	private final UUID roomTypeId;
	private final String guestName;
	private final DateRange stay;
	private final int guests;
	private final BigDecimal amount;
	private Status status = Status.PENDING_PAYMENT;

	public Booking(UUID roomTypeId, String guestName, DateRange stay, int guests, BigDecimal amount) {
		this.id = UUID.randomUUID();
		this.roomTypeId = roomTypeId;
		this.guestName = guestName;
		this.stay = stay;
		this.guests = guests;
		this.amount = amount;
	}

	public void requirePendingPayment() {
		if (status != Status.PENDING_PAYMENT) {
			throw new InvalidStateException("Booking is " + status);
		}
	}

	public void confirm() {
		requirePendingPayment();
		status = Status.CONFIRMED;
	}

	public void cancel() {
		if (status == Status.CANCELLED) {
			throw new InvalidStateException("Booking is already cancelled");
		}
		status = Status.CANCELLED;
	}

	public boolean occupies(LocalDate night) {
		return status != Status.CANCELLED && stay.contains(night);
	}

	public UUID getId() {
		return id;
	}

	public UUID getRoomTypeId() {
		return roomTypeId;
	}

	public String getGuestName() {
		return guestName;
	}

	public DateRange getStay() {
		return stay;
	}

	public int getGuests() {
		return guests;
	}

	public BigDecimal getAmount() {
		return amount;
	}

	public Status getStatus() {
		return status;
	}

}
