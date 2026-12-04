package com.example.hotelbooking.property.model;

import java.util.List;
import java.util.Set;
import java.util.UUID;

import com.example.hotelbooking.common.error.InvalidInputException;

public record Property(UUID id, UUID ownerId, String name, String city, String locality, Integer starRating,
		Set<Amenity> amenities, List<RoomType> roomTypes) {

	public Property {
		if (starRating != null && (starRating < 1 || starRating > 5)) {
			throw new InvalidInputException("starRating must be between 1 and 5");
		}
		if (roomTypes == null || roomTypes.isEmpty()) {
			throw new InvalidInputException("A property needs at least one room type");
		}
		amenities = amenities == null ? Set.of() : Set.copyOf(amenities);
		roomTypes = List.copyOf(roomTypes);
	}

}
