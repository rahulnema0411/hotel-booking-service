package com.example.hotelbooking.booking;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Service;

import com.example.hotelbooking.DateRange;
import com.example.hotelbooking.booking.model.Booking;
import com.example.hotelbooking.booking.model.RefundPolicy;
import com.example.hotelbooking.booking.repository.BookingRepository;
import com.example.hotelbooking.property.model.Property.RoomType;
import com.example.hotelbooking.property.repository.PropertyRepository;

@Service
public class BookingService {

	public record Cancellation(UUID bookingId, Booking.Status status, BigDecimal refundAmount) {
	}

	private final PropertyRepository properties;
	private final BookingRepository bookings;
	private final AvailabilityService availability;
	private final RefundPolicy refundPolicy;
	private final Clock clock;
	private final Map<UUID, Object> roomLocks = new ConcurrentHashMap<>();

	public BookingService(PropertyRepository properties, BookingRepository bookings, AvailabilityService availability,
			RefundPolicy refundPolicy, Clock clock) {
		this.properties = properties;
		this.bookings = bookings;
		this.availability = availability;
		this.refundPolicy = refundPolicy;
		this.clock = clock;
	}

	public Booking book(UUID roomTypeId, String guestName, DateRange stay, int guests) {
		RoomType room = properties.findRoomType(roomTypeId).orElseThrow();
		if (guests > room.maxGuests()) {
			throw new IllegalArgumentException("This room fits at most " + room.maxGuests() + " guests");
		}
		synchronized (roomLocks.computeIfAbsent(roomTypeId, id -> new Object())) {
			if (!availability.isAvailable(room, stay)) {
				throw new IllegalStateException("Room not available for these dates");
			}
			return bookings.save(new Booking(roomTypeId, guestName, stay, guests, room.priceFor(stay)));
		}
	}

	public Cancellation cancel(UUID bookingId) {
		Booking booking = find(bookingId);
		synchronized (booking) {
			BigDecimal refund = booking.getStatus() == Booking.Status.CONFIRMED
					? refundPolicy.refundFor(booking, LocalDate.now(clock))
					: BigDecimal.ZERO;
			booking.cancel();
			bookings.save(booking);
			return new Cancellation(bookingId, booking.getStatus(), refund);
		}
	}

	public Booking find(UUID bookingId) {
		return bookings.findById(bookingId).orElseThrow();
	}

}
