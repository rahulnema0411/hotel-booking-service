package com.example.hotelbooking.common;

import java.time.LocalDate;
import java.util.stream.Stream;

import com.example.hotelbooking.common.error.InvalidInputException;

public record DateRange(LocalDate checkIn, LocalDate checkOut) {

	public DateRange {
		if (checkIn == null || checkOut == null) {
			throw new InvalidInputException("checkIn and checkOut are required");
		}
		if (!checkOut.isAfter(checkIn)) {
			throw new InvalidInputException("checkOut must be after checkIn");
		}
	}

	public Stream<LocalDate> nights() {
		return checkIn.datesUntil(checkOut);
	}

	public boolean contains(LocalDate night) {
		return !night.isBefore(checkIn) && night.isBefore(checkOut);
	}

}
