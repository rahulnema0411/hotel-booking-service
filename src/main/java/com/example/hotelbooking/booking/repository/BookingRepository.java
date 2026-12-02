package com.example.hotelbooking.booking.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.example.hotelbooking.booking.model.Booking;

public interface BookingRepository {

	Booking save(Booking booking);

	Optional<Booking> findById(UUID id);

	List<Booking> findByRoomTypeId(UUID roomTypeId);

}
