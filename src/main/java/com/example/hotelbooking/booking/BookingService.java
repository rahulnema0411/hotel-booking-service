package com.example.hotelbooking.booking;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Service;

import com.example.hotelbooking.booking.model.Booking;
import com.example.hotelbooking.booking.refund.RefundIssuer;
import com.example.hotelbooking.booking.refund.RefundPolicy;
import com.example.hotelbooking.booking.repository.BookingRepository;
import com.example.hotelbooking.common.DateRange;
import com.example.hotelbooking.common.error.InvalidInputException;
import com.example.hotelbooking.common.error.NotFoundException;
import com.example.hotelbooking.common.error.RoomUnavailableException;
import com.example.hotelbooking.property.model.RoomType;
import com.example.hotelbooking.property.repository.PropertyRepository;

@Service
public class BookingService {

	public record Cancellation(UUID bookingId, Booking.Status status, BigDecimal refundAmount) {
	}

	private final PropertyRepository properties;
	private final BookingRepository bookings;
	private final AvailabilityService availability;
	private final RefundPolicy refundPolicy;
	private final RefundIssuer refunds;
	private final Clock clock;
	private final Map<UUID, Object> roomLocks = new ConcurrentHashMap<>();

	public BookingService(PropertyRepository properties, BookingRepository bookings, AvailabilityService availability,
			RefundPolicy refundPolicy, RefundIssuer refunds, Clock clock) {
		this.properties = properties;
		this.bookings = bookings;
		this.availability = availability;
		this.refundPolicy = refundPolicy;
		this.refunds = refunds;
		this.clock = clock;
	}

	public Booking book(UUID roomTypeId, String guestName, DateRange stay, int guests) {
		RoomType room = properties.findRoomType(roomTypeId)
			.orElseThrow(() -> new NotFoundException("Room type not found"));
		if (guests > room.maxGuests()) {
			throw new InvalidInputException("This room fits at most " + room.maxGuests() + " guests");
		}
		if (stay.checkIn().isBefore(LocalDate.now(clock))) {
			throw new InvalidInputException("checkIn cannot be in the past");
		}
		synchronized (roomLocks.computeIfAbsent(roomTypeId, id -> new Object())) {
			if (!availability.isAvailable(room, stay)) {
				throw new RoomUnavailableException("Room not available for these dates");
			}
			return bookings.save(new Booking(roomTypeId, guestName, stay, guests, room.priceFor(stay)));
		}
	}

	public Booking requirePendingPayment(UUID bookingId) {
		Booking booking = find(bookingId);
		booking.requirePendingPayment();
		return booking;
	}

	public Booking confirmPayment(UUID bookingId) {
		Booking booking = find(bookingId);
		synchronized (booking) {
			booking.confirm();
			return bookings.save(booking);
		}
	}

	public Cancellation cancel(UUID bookingId) {
		Booking booking = find(bookingId);
		synchronized (booking) {
			BigDecimal refund = booking.getStatus() == Booking.Status.CONFIRMED
					? refundPolicy.refundFor(booking, LocalDate.now(clock))
					: BigDecimal.ZERO;
			if (refund.signum() > 0) {
				refunds.refund(bookingId, refund);
			}
			booking.cancel();
			bookings.save(booking);
			return new Cancellation(bookingId, booking.getStatus(), refund);
		}
	}

	public Booking find(UUID bookingId) {
		return bookings.findById(bookingId).orElseThrow(() -> new NotFoundException("Booking not found"));
	}

}
