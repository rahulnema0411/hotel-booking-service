package com.example.hotelbooking.booking.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

import com.example.hotelbooking.booking.BookingService;
import com.example.hotelbooking.booking.BookingService.Cancellation;
import com.example.hotelbooking.booking.model.Booking;
import com.example.hotelbooking.common.DateRange;
import com.example.hotelbooking.common.error.RoomUnavailableException;

@WebMvcTest(BookingController.class)
class BookingControllerTest {

	private static final UUID ROOM_TYPE_ID = UUID.randomUUID();
	private static final DateRange STAY = new DateRange(LocalDate.of(2026, 12, 20), LocalDate.of(2026, 12, 22));

	@Autowired
	private MockMvcTester mvc;

	@MockitoBean
	private BookingService bookingService;

	@Test
	void createsBooking() {
		given(bookingService.book(ROOM_TYPE_ID, "Asha", STAY, 2))
			.willReturn(new Booking(ROOM_TYPE_ID, "Asha", STAY, 2, new BigDecimal("10000")));

		assertThat(book(bookingJson("Asha"))).hasStatus(HttpStatus.CREATED)
			.bodyJson()
			.extractingPath("$.status")
			.isEqualTo("PENDING_PAYMENT");
	}

	@Test
	void rejectsMissingGuestName() {
		assertThat(book(bookingJson(""))).hasStatus(HttpStatus.BAD_REQUEST);
	}

	@Test
	void returnsConflictWhenRoomIsTaken() {
		given(bookingService.book(any(), any(), any(), anyInt()))
			.willThrow(new RoomUnavailableException("Room not available for these dates"));

		assertThat(book(bookingJson("Asha"))).hasStatus(HttpStatus.CONFLICT);
	}

	@Test
	void cancelReturnsRefundAmount() {
		UUID bookingId = UUID.randomUUID();
		given(bookingService.cancel(eq(bookingId)))
			.willReturn(new Cancellation(bookingId, Booking.Status.CANCELLED, new BigDecimal("10000")));

		assertThat(mvc.post().uri("/api/bookings/{bookingId}/cancellation", bookingId)).hasStatus(HttpStatus.OK)
			.bodyJson()
			.extractingPath("$.refundAmount")
			.isEqualTo(10000);
	}

	private MockMvcTester.MockMvcRequestBuilder book(String json) {
		return mvc.post().uri("/api/bookings").contentType(MediaType.APPLICATION_JSON).content(json);
	}

	private String bookingJson(String guestName) {
		return """
				{ "roomTypeId": "%s", "guestName": "%s", "checkIn": "2026-12-20", "checkOut": "2026-12-22", "guests": 2 }
				""".formatted(ROOM_TYPE_ID, guestName);
	}

}
