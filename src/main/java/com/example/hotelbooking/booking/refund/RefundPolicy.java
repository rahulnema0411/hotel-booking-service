package com.example.hotelbooking.booking.refund;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.example.hotelbooking.booking.model.Booking;

@FunctionalInterface
public interface RefundPolicy {

	BigDecimal refundFor(Booking booking, LocalDate cancelledOn);

	static RefundPolicy fullRefundBeforeCheckIn() {
		return (booking, cancelledOn) -> cancelledOn.isBefore(booking.getStay().checkIn())
				? booking.getAmount()
				: BigDecimal.ZERO;
	}

}
