package com.example.hotelbooking.property.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

import com.example.hotelbooking.common.error.NotFoundException;
import com.example.hotelbooking.property.PropertyService;
import com.example.hotelbooking.property.model.Amenity;
import com.example.hotelbooking.property.model.Owner;
import com.example.hotelbooking.property.search.SearchCriteria;

@WebMvcTest(PropertyController.class)
class PropertyControllerTest {

	private static final String PROPERTY_JSON = """
			{ "name": "Taj Goa", "city": "Goa", "locality": "Candolim", "starRating": 5,
			  "roomTypes": [ { "name": "Suite", "maxGuests": 2, "totalRooms": 3, "pricePerNight": 5000 } ] }
			""";

	@Autowired
	private MockMvcTester mvc;

	@MockitoBean
	private PropertyService propertyService;

	@Test
	void registersOwner() {
		UUID ownerId = UUID.randomUUID();
		given(propertyService.registerOwner("Taj Group")).willReturn(new Owner(ownerId, "Taj Group"));

		assertThat(mvc.post().uri("/api/owners").contentType(MediaType.APPLICATION_JSON).content("""
				{ "name": "Taj Group" }
				""")).hasStatus(HttpStatus.CREATED).bodyJson().extractingPath("$.id").isEqualTo(ownerId.toString());
	}

	@Test
	void rejectsBlankOwnerName() {
		assertThat(mvc.post().uri("/api/owners").contentType(MediaType.APPLICATION_JSON).content("""
				{ "name": " " }
				""")).hasStatus(HttpStatus.BAD_REQUEST);
	}

	@Test
	void returnsNotFoundForUnknownOwner() {
		given(propertyService.addProperty(any())).willThrow(new NotFoundException("Owner not found"));

		assertThat(mvc.post().uri("/api/owners/{ownerId}/properties", UUID.randomUUID())
			.contentType(MediaType.APPLICATION_JSON)
			.content(PROPERTY_JSON)).hasStatus(HttpStatus.NOT_FOUND);
	}

	@Test
	void bindsSearchParametersIntoCriteria() {
		given(propertyService.search(any())).willReturn(List.of());

		assertThat(mvc.get().uri("/api/properties?city=Goa&checkIn=2026-12-20&checkOut=2026-12-22&guests=2"
				+ "&maxPrice=6000&amenities=POOL&minStars=4")).hasStatus(HttpStatus.OK);

		ArgumentCaptor<SearchCriteria> criteria = ArgumentCaptor.forClass(SearchCriteria.class);
		verify(propertyService).search(criteria.capture());
		assertThat(criteria.getValue()).isEqualTo(new SearchCriteria("Goa", null, LocalDate.of(2026, 12, 20),
				LocalDate.of(2026, 12, 22), 2, null, new BigDecimal("6000"), Set.of(Amenity.POOL), 4));
	}

}
