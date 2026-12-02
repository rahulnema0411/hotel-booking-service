package com.example.hotelbooking.property.web;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import com.example.hotelbooking.property.PropertyService;
import com.example.hotelbooking.property.model.Owner;
import com.example.hotelbooking.property.model.Property;
import com.example.hotelbooking.property.model.Property.Amenity;
import com.example.hotelbooking.property.model.Property.RoomType;
import com.example.hotelbooking.property.model.SearchCriteria;

@RestController
@RequestMapping("/api")
public class PropertyController {

	private final PropertyService propertyService;

	public PropertyController(PropertyService propertyService) {
		this.propertyService = propertyService;
	}

	@PostMapping("/owners")
	@ResponseStatus(HttpStatus.CREATED)
	public Owner registerOwner(@Valid @RequestBody OwnerRequest request) {
		return propertyService.registerOwner(request.name());
	}

	@PostMapping("/owners/{ownerId}/properties")
	@ResponseStatus(HttpStatus.CREATED)
	public Property addProperty(@PathVariable UUID ownerId, @Valid @RequestBody PropertyRequest request) {
		return propertyService.addProperty(request.toProperty(ownerId));
	}

	@GetMapping("/properties")
	public List<Property> search(SearchCriteria criteria) {
		return propertyService.search(criteria);
	}

	record OwnerRequest(@NotBlank String name) {
	}

	record PropertyRequest(@NotBlank String name, @NotBlank String city, @NotBlank String locality, int starRating,
			Set<Amenity> amenities, @NotEmpty List<@Valid RoomRequest> roomTypes) {

		Property toProperty(UUID ownerId) {
			List<RoomType> rooms = roomTypes.stream()
				.map(room -> new RoomType(UUID.randomUUID(), room.name(), room.maxGuests(), room.totalRooms(), room.pricePerNight()))
				.toList();
			return new Property(UUID.randomUUID(), ownerId, name, city, locality, starRating, amenities, rooms);
		}

	}

	record RoomRequest(@NotBlank String name, int maxGuests, int totalRooms, @NotNull BigDecimal pricePerNight) {
	}

}
