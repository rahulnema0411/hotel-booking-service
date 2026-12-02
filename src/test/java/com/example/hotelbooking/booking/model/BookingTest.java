package com.example.hotelbooking.booking.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.example.hotelbooking.common.DateRange;
import com.example.hotelbooking.common.error.InvalidStateException;

class BookingTest {

	private final Booking booking = new Booking(UUID.randomUUID(), "Asha",
			new DateRange(LocalDate.of(2026, 12, 10), LocalDate.of(2026, 12, 12)), 2, new BigDecimal("2000"));

	@Test
	void startsAwaitingPayment() {
		assertThat(booking.getStatus()).isEqualTo(Booking.Status.PENDING_PAYMENT);
	}

	@Test
	void confirmsFromPendingPayment() {
		booking.confirm();

		assertThat(booking.getStatus()).isEqualTo(Booking.Status.CONFIRMED);
	}

	@Test
	void cannotConfirmTwice() {
		booking.confirm();

		assertThatExceptionOfType(InvalidStateException.class).isThrownBy(booking::confirm);
	}

	@Test
	void cannotConfirmCancelledBooking() {
		booking.cancel();

		assertThatExceptionOfType(InvalidStateException.class).isThrownBy(booking::confirm);
	}

	@Test
	void cannotCancelTwice() {
		booking.cancel();

		assertThatExceptionOfType(InvalidStateException.class).isThrownBy(booking::cancel);
	}

	@Test
	void cancelledBookingNoLongerOccupiesNights() {
		LocalDate night = LocalDate.of(2026, 12, 10);
		assertThat(booking.occupies(night)).isTrue();

		booking.cancel();

		assertThat(booking.occupies(night)).isFalse();
	}

}
