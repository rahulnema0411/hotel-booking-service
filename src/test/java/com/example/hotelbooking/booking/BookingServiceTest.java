package com.example.hotelbooking.booking;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.stream.IntStream;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.example.hotelbooking.booking.BookingService.Cancellation;
import com.example.hotelbooking.booking.model.Booking;
import com.example.hotelbooking.booking.refund.RefundPolicy;
import com.example.hotelbooking.booking.repository.BookingRepository;
import com.example.hotelbooking.booking.repository.DatabaseBookingRepository;
import com.example.hotelbooking.common.DateRange;
import com.example.hotelbooking.common.error.InvalidInputException;
import com.example.hotelbooking.common.error.NotFoundException;
import com.example.hotelbooking.common.error.RoomUnavailableException;
import com.example.hotelbooking.property.model.Property;
import com.example.hotelbooking.property.model.RoomType;
import com.example.hotelbooking.property.repository.DatabasePropertyRepository;
import com.example.hotelbooking.property.repository.PropertyRepository;

class BookingServiceTest {

	private static final LocalDate TODAY = LocalDate.of(2026, 12, 1);

	private final PropertyRepository properties = new DatabasePropertyRepository();
	private final BookingRepository bookings = new DatabaseBookingRepository();
	private final List<BigDecimal> refundsIssued = new ArrayList<>();
	private final BookingService bookingService = new BookingService(properties, bookings,
			new AvailabilityService(bookings), RefundPolicy.fullRefundBeforeCheckIn(),
			(bookingId, amount) -> refundsIssued.add(amount),
			Clock.fixed(TODAY.atStartOfDay().toInstant(ZoneOffset.UTC), ZoneOffset.UTC));
	private final RoomType singleRoom = new RoomType(UUID.randomUUID(), "Deluxe", 2, 1, new BigDecimal("1000"));

	@BeforeEach
	void setUp() {
		properties.save(new Property(UUID.randomUUID(), UUID.randomUUID(), "Sea Breeze", "Goa", "Calangute", 4,
				Set.of(), List.of(singleRoom)));
	}

	@Test
	void createsPendingBookingPricedPerNight() {
		Booking booking = book(stay(10, 12));

		assertThat(booking.getStatus()).isEqualTo(Booking.Status.PENDING_PAYMENT);
		assertThat(booking.getAmount()).isEqualByComparingTo("2000");
	}

	@Test
	void rejectsOverlappingBookingForLastRoom() {
		book(stay(10, 12));

		assertThatExceptionOfType(RoomUnavailableException.class).isThrownBy(() -> book(stay(11, 13)));
	}

	@Test
	void allowsBackToBackStays() {
		book(stay(10, 12));

		assertThat(book(stay(12, 14)).getStatus()).isEqualTo(Booking.Status.PENDING_PAYMENT);
	}

	@Test
	void rejectsMoreGuestsThanRoomAllows() {
		assertThatExceptionOfType(InvalidInputException.class)
			.isThrownBy(() -> bookingService.book(singleRoom.id(), "Asha", stay(10, 12), 3));
	}

	@Test
	void rejectsCheckInBeforeToday() {
		assertThatExceptionOfType(InvalidInputException.class).isThrownBy(() -> book(stay(-1, 2)));
	}

	@Test
	void rejectsUnknownRoomType() {
		assertThatExceptionOfType(NotFoundException.class)
			.isThrownBy(() -> bookingService.book(UUID.randomUUID(), "Asha", stay(10, 12), 1));
	}

	@Test
	void confirmsPendingBooking() {
		Booking booking = book(stay(10, 12));

		assertThat(bookingService.confirmPayment(booking.getId()).getStatus()).isEqualTo(Booking.Status.CONFIRMED);
	}

	@Test
	void cancellationReleasesInventory() {
		Booking booking = book(stay(10, 12));

		bookingService.cancel(booking.getId());

		assertThat(book(stay(10, 12)).getStatus()).isEqualTo(Booking.Status.PENDING_PAYMENT);
	}

	@Test
	void refundsConfirmedBookingCancelledBeforeCheckIn() {
		Booking booking = book(stay(10, 12));
		bookingService.confirmPayment(booking.getId());

		Cancellation cancellation = bookingService.cancel(booking.getId());

		assertThat(cancellation.status()).isEqualTo(Booking.Status.CANCELLED);
		assertThat(cancellation.refundAmount()).isEqualByComparingTo("2000");
		assertThat(refundsIssued).singleElement().satisfies(amount -> assertThat(amount).isEqualByComparingTo("2000"));
	}

	@Test
	void doesNotRefundOnOrAfterCheckIn() {
		Booking booking = book(stay(0, 2));
		bookingService.confirmPayment(booking.getId());

		assertThat(bookingService.cancel(booking.getId()).refundAmount()).isEqualByComparingTo("0");
		assertThat(refundsIssued).isEmpty();
	}

	@Test
	void doesNotRefundUnpaidBooking() {
		Booking booking = book(stay(10, 12));

		assertThat(bookingService.cancel(booking.getId()).refundAmount()).isEqualByComparingTo("0");
		assertThat(refundsIssued).isEmpty();
	}

	@Test
	void onlyOneConcurrentRequestGetsTheLastRoom() throws Exception {
		int attempts = 20;
		CountDownLatch start = new CountDownLatch(1);
		Callable<Boolean> attempt = () -> {
			start.await();
			try {
				book(stay(10, 12));
				return true;
			}
			catch (RoomUnavailableException exception) {
				return false;
			}
		};

		ExecutorService executor = Executors.newFixedThreadPool(attempts);
		List<Future<Boolean>> results = IntStream.range(0, attempts).mapToObj(i -> executor.submit(attempt)).toList();
		start.countDown();

		long successes = 0;
		for (Future<Boolean> result : results) {
			successes += result.get() ? 1 : 0;
		}
		executor.shutdown();

		assertThat(successes).isEqualTo(1);
	}

	private Booking book(DateRange stay) {
		return bookingService.book(singleRoom.id(), "Asha", stay, 2);
	}

	private DateRange stay(int fromDaysAhead, int toDaysAhead) {
		return new DateRange(TODAY.plusDays(fromDaysAhead), TODAY.plusDays(toDaysAhead));
	}

}
