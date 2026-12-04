package com.example.hotelbooking.property.search;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SearchFilters {

	@Bean
	public SearchFilter byCity() {
		return (property, room, criteria) -> criteria.city() == null || property.city().equalsIgnoreCase(criteria.city());
	}

	@Bean
	public SearchFilter byLocality() {
		return (property, room, criteria) -> criteria.locality() == null
				|| property.locality().equalsIgnoreCase(criteria.locality());
	}

	@Bean
	public SearchFilter byGuests() {
		return (property, room, criteria) -> criteria.guests() == null || room.maxGuests() >= criteria.guests();
	}

	@Bean
	public SearchFilter byPrice() {
		return (property, room, criteria) ->
			(criteria.minPrice() == null || room.pricePerNight().compareTo(criteria.minPrice()) >= 0)
				&& (criteria.maxPrice() == null || room.pricePerNight().compareTo(criteria.maxPrice()) <= 0);
	}

	@Bean
	public SearchFilter byAmenities() {
		return (property, room, criteria) -> criteria.amenities() == null
				|| property.amenities().containsAll(criteria.amenities());
	}

	@Bean
	public SearchFilter byStars() {
		return (property, room, criteria) -> criteria.minStars() == null
				|| property.starRating() != null && property.starRating() >= criteria.minStars();
	}

}
