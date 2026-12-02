package com.example.hotelbooking.common;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;

import com.example.hotelbooking.common.error.InvalidInputException;

class DateRangeTest {

	private static final LocalDate DEC_10 = LocalDate.of(2026, 12, 10);

	@Test
	void rejectsCheckOutNotAfterCheckIn() {
		assertThatExceptionOfType(InvalidInputException.class).isThrownBy(() -> new DateRange(DEC_10, DEC_10));
		assertThatExceptionOfType(InvalidInputException.class).isThrownBy(() -> new DateRange(DEC_10, DEC_10.minusDays(1)));
	}

	@Test
	void rejectsMissingDates() {
		assertThatExceptionOfType(InvalidInputException.class).isThrownBy(() -> new DateRange(DEC_10, null));
	}

	@Test
	void countsNightsExcludingCheckOutDay() {
		DateRange stay = new DateRange(DEC_10, DEC_10.plusDays(3));

		assertThat(stay.nights()).containsExactly(DEC_10, DEC_10.plusDays(1), DEC_10.plusDays(2));
		assertThat(stay.contains(DEC_10.plusDays(3))).isFalse();
	}

}
