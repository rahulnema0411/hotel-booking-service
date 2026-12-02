package com.example.hotelbooking.property.model;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import com.example.hotelbooking.DateRange;

public record Property(UUID id, UUID ownerId, String name, String city, String locality, int starRating,
		Set<Amenity> amenities, List<RoomType> roomTypes) {

	public Property {
		if (starRating < 1 || starRating > 5) {
			throw new IllegalArgumentException("starRating must be between 1 and 5");
		}
		if (roomTypes == null || roomTypes.isEmpty()) {
			throw new IllegalArgumentException("A property needs at least one room type");
		}
		amenities = amenities == null ? Set.of() : Set.copyOf(amenities);
		roomTypes = List.copyOf(roomTypes);
	}

	public enum Amenity {
		WIFI, POOL, PARKING, GYM, SPA, RESTAURANT, AIR_CONDITIONING, BREAKFAST
	}

	public record RoomType(UUID id, String name, int maxGuests, int totalRooms, BigDecimal pricePerNight) {

		public RoomType {
			if (maxGuests < 1 || totalRooms < 1) {
				throw new IllegalArgumentException("maxGuests and totalRooms must be at least 1");
			}
			if (pricePerNight == null || pricePerNight.signum() <= 0) {
				throw new IllegalArgumentException("pricePerNight must be positive");
			}
		}

		public BigDecimal priceFor(DateRange stay) {
			return pricePerNight.multiply(BigDecimal.valueOf(stay.nights().count()));
		}

	}

}
