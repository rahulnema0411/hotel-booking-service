package com.example.hotelbooking.booking.model;

import java.math.BigDecimal;
import java.time.LocalDate;

@FunctionalInterface
public interface RefundPolicy {

	BigDecimal refundFor(Booking booking, LocalDate cancelledOn);

	static RefundPolicy fullRefundBeforeCheckIn() {
		return (booking, cancelledOn) -> cancelledOn.isBefore(booking.getStay().checkIn())
				? booking.getAmount()
				: BigDecimal.ZERO;
	}

}
