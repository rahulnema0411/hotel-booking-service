package com.example.hotelbooking.booking.repository;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Repository;

import com.example.hotelbooking.booking.model.Booking;

@Repository
public class DatabaseBookingRepository implements BookingRepository {

	private final Map<UUID, Booking> bookings = new ConcurrentHashMap<>();

	@Override
	public Booking save(Booking booking) {
		bookings.put(booking.getId(), booking);
		return booking;
	}

	@Override
	public Optional<Booking> findById(UUID id) {
		return Optional.ofNullable(bookings.get(id));
	}

	@Override
	public List<Booking> findByRoomTypeId(UUID roomTypeId) {
		return bookings.values().stream()
			.filter(booking -> booking.getRoomTypeId().equals(roomTypeId))
			.toList();
	}

}
