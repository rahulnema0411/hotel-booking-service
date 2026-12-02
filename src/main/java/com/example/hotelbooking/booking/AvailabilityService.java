package com.example.hotelbooking.booking;

import java.util.List;

import org.springframework.stereotype.Service;

import com.example.hotelbooking.DateRange;
import com.example.hotelbooking.booking.model.Booking;
import com.example.hotelbooking.booking.repository.BookingRepository;
import com.example.hotelbooking.property.model.Property;
import com.example.hotelbooking.property.model.Property.RoomType;
import com.example.hotelbooking.property.model.SearchCriteria;
import com.example.hotelbooking.property.search.SearchFilter;

@Service
public class AvailabilityService implements SearchFilter {

	private final BookingRepository bookings;

	public AvailabilityService(BookingRepository bookings) {
		this.bookings = bookings;
	}

	public boolean isAvailable(RoomType room, DateRange stay) {
		List<Booking> roomBookings = bookings.findByRoomTypeId(room.id());
		return stay.nights().allMatch(night ->
			roomBookings.stream().filter(booking -> booking.occupies(night)).count() < room.totalRooms());
	}

	@Override
	public boolean matches(Property property, RoomType room, SearchCriteria criteria) {
		return criteria.stay().map(stay -> isAvailable(room, stay)).orElse(true);
	}

}
