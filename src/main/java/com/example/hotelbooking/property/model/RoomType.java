package com.example.hotelbooking.property.model;

import java.math.BigDecimal;
import java.util.UUID;

import com.example.hotelbooking.common.DateRange;
import com.example.hotelbooking.common.error.InvalidInputException;

public record RoomType(UUID id, String name, int maxGuests, int totalRooms, BigDecimal pricePerNight) {

	public RoomType {
		if (maxGuests < 1 || totalRooms < 1) {
			throw new InvalidInputException("maxGuests and totalRooms must be at least 1");
		}
		if (pricePerNight == null || pricePerNight.signum() <= 0) {
			throw new InvalidInputException("pricePerNight must be positive");
		}
	}

	public BigDecimal priceFor(DateRange stay) {
		return pricePerNight.multiply(BigDecimal.valueOf(stay.nights().count()));
	}

}
