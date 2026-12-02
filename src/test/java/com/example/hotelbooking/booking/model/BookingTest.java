package com.example.hotelbooking.booking.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalStateException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.example.hotelbooking.DateRange;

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

		assertThatIllegalStateException().isThrownBy(booking::confirm);
	}

	@Test
	void cannotConfirmCancelledBooking() {
		booking.cancel();

		assertThatIllegalStateException().isThrownBy(booking::confirm);
	}

	@Test
	void cannotCancelTwice() {
		booking.cancel();

		assertThatIllegalStateException().isThrownBy(booking::cancel);
	}

	@Test
	void cancelledBookingNoLongerOccupiesNights() {
		LocalDate night = LocalDate.of(2026, 12, 10);
		assertThat(booking.occupies(night)).isTrue();

		booking.cancel();

		assertThat(booking.occupies(night)).isFalse();
	}

}
