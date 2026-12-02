package com.example.hotelbooking.property.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;
import java.util.Set;

import com.example.hotelbooking.DateRange;
import com.example.hotelbooking.property.model.Property.Amenity;

public record SearchCriteria(String city, String locality, LocalDate checkIn, LocalDate checkOut, Integer guests,
		BigDecimal minPrice, BigDecimal maxPrice, Set<Amenity> amenities, Integer minStars) {

	public Optional<DateRange> stay() {
		if (checkIn == null && checkOut == null) {
			return Optional.empty();
		}
		return Optional.of(new DateRange(checkIn, checkOut));
	}

}
