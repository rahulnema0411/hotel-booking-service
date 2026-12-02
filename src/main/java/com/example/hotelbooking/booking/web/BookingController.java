package com.example.hotelbooking.booking.web;

import java.time.LocalDate;
import java.util.UUID;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import com.example.hotelbooking.booking.BookingService;
import com.example.hotelbooking.booking.BookingService.Cancellation;
import com.example.hotelbooking.booking.model.Booking;
import com.example.hotelbooking.common.DateRange;

@RestController
@RequestMapping("/api/bookings")
public class BookingController {

	private final BookingService bookingService;

	public BookingController(BookingService bookingService) {
		this.bookingService = bookingService;
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public Booking book(@Valid @RequestBody BookingRequest request) {
		return bookingService.book(request.roomTypeId(), request.guestName(),
				new DateRange(request.checkIn(), request.checkOut()), request.guests());
	}

	@PostMapping("/{bookingId}/cancellation")
	public Cancellation cancel(@PathVariable UUID bookingId) {
		return bookingService.cancel(bookingId);
	}

	record BookingRequest(@NotNull UUID roomTypeId, @NotBlank String guestName, @NotNull LocalDate checkIn,
			@NotNull LocalDate checkOut, @Positive int guests) {
	}

}
