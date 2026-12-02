package com.example.hotelbooking.booking.refund;

import java.math.BigDecimal;
import java.util.UUID;

public interface RefundIssuer {

	void refund(UUID bookingId, BigDecimal amount);

}
