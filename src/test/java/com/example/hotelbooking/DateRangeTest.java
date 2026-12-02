package com.example.hotelbooking;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;

class DateRangeTest {

	private static final LocalDate DEC_10 = LocalDate.of(2026, 12, 10);

	@Test
	void rejectsCheckOutNotAfterCheckIn() {
		assertThatIllegalArgumentException().isThrownBy(() -> new DateRange(DEC_10, DEC_10));
		assertThatIllegalArgumentException().isThrownBy(() -> new DateRange(DEC_10, DEC_10.minusDays(1)));
	}

	@Test
	void rejectsMissingDates() {
		assertThatIllegalArgumentException().isThrownBy(() -> new DateRange(DEC_10, null));
	}

	@Test
	void countsNightsExcludingCheckOutDay() {
		DateRange stay = new DateRange(DEC_10, DEC_10.plusDays(3));

		assertThat(stay.nights()).containsExactly(DEC_10, DEC_10.plusDays(1), DEC_10.plusDays(2));
		assertThat(stay.contains(DEC_10.plusDays(3))).isFalse();
	}

}
