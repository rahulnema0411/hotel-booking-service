package com.example.hotelbooking.property;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.example.hotelbooking.booking.AvailabilityService;
import com.example.hotelbooking.booking.BookingService;
import com.example.hotelbooking.booking.model.Booking;
import com.example.hotelbooking.booking.refund.RefundPolicy;
import com.example.hotelbooking.booking.repository.BookingRepository;
import com.example.hotelbooking.booking.repository.DatabaseBookingRepository;
import com.example.hotelbooking.common.DateRange;
import com.example.hotelbooking.property.model.Amenity;
import com.example.hotelbooking.property.model.Property;
import com.example.hotelbooking.property.model.RoomType;
import com.example.hotelbooking.property.repository.DatabaseOwnerRepository;
import com.example.hotelbooking.property.repository.DatabasePropertyRepository;
import com.example.hotelbooking.property.repository.PropertyRepository;
import com.example.hotelbooking.property.search.SearchCriteria;
import com.example.hotelbooking.property.search.SearchFilters;

class PropertySearchTest {

	private static final LocalDate CHECK_IN = LocalDate.of(2026, 12, 10);
	private static final LocalDate CHECK_OUT = LocalDate.of(2026, 12, 12);

	private final PropertyRepository properties = new DatabasePropertyRepository();
	private final BookingRepository bookings = new DatabaseBookingRepository();
	private final AvailabilityService availability = new AvailabilityService(bookings);
	private final BookingService bookingService = new BookingService(properties, bookings, availability,
			RefundPolicy.fullRefundBeforeCheckIn(), (bookingId, amount) -> {
			}, Clock.fixed(CHECK_IN.minusDays(5).atStartOfDay().toInstant(ZoneOffset.UTC), ZoneOffset.UTC));
	private final SearchFilters filters = new SearchFilters();
	private final PropertyService propertyService = new PropertyService(new DatabaseOwnerRepository(), properties,
			List.of(filters.byCity(), filters.byLocality(), filters.byGuests(), filters.byPrice(), filters.byAmenities(),
					filters.byStars(), availability));

	private final RoomType budgetRoom = new RoomType(UUID.randomUUID(), "Standard", 2, 1, new BigDecimal("1500"));
	private final RoomType suite = new RoomType(UUID.randomUUID(), "Suite", 4, 1, new BigDecimal("8000"));
	private Property budgetHotel;
	private Property luxuryHotel;

	@BeforeEach
	void setUp() {
		UUID chainOwner = UUID.randomUUID();
		budgetHotel = properties.save(new Property(UUID.randomUUID(), chainOwner, "Budget Inn", "Goa", "Panjim", 3,
				Set.of(Amenity.WIFI), List.of(budgetRoom)));
		luxuryHotel = properties.save(new Property(UUID.randomUUID(), chainOwner, "Palm Resort", "Goa", "Candolim", 5,
				Set.of(Amenity.WIFI, Amenity.POOL), List.of(suite)));
		properties.save(new Property(UUID.randomUUID(), UUID.randomUUID(), "City Stay", "Pune", "Baner", 4,
				Set.of(Amenity.WIFI), List.of(new RoomType(UUID.randomUUID(), "Standard", 2, 5, new BigDecimal("2000")))));
	}

	@Test
	void filtersByCity() {
		assertThat(search(criteria("goa", null, null, null, null))).containsExactlyInAnyOrder(budgetHotel, luxuryHotel);
	}

	@Test
	void combinesFilters() {
		assertThat(search(criteria("Goa", 3, new BigDecimal("5000"), Set.of(Amenity.POOL), 5))).containsExactly(luxuryHotel);
	}

	@Test
	void excludesPropertiesWithNoRoomForTheStay() {
		bookingService.book(budgetRoom.id(), "Asha", new DateRange(CHECK_IN, CHECK_OUT), 2);

		assertThat(search(criteria("Goa", null, null, null, null))).containsExactly(luxuryHotel);
	}

	@Test
	void cancelledBookingMakesPropertyDiscoverableAgain() {
		Booking booking = bookingService.book(budgetRoom.id(), "Asha", new DateRange(CHECK_IN, CHECK_OUT), 2);

		bookingService.cancel(booking.getId());

		assertThat(search(criteria("Goa", null, null, null, null))).contains(budgetHotel);
	}

	private List<Property> search(SearchCriteria criteria) {
		return propertyService.search(criteria);
	}

	private SearchCriteria criteria(String city, Integer guests, BigDecimal minPrice, Set<Amenity> amenities,
			Integer minStars) {
		return new SearchCriteria(city, null, CHECK_IN, CHECK_OUT, guests, minPrice, null, amenities, minStars);
	}

}
