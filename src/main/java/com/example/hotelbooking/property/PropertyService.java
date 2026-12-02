package com.example.hotelbooking.property;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.example.hotelbooking.common.error.NotFoundException;
import com.example.hotelbooking.property.model.Owner;
import com.example.hotelbooking.property.model.Property;
import com.example.hotelbooking.property.repository.OwnerRepository;
import com.example.hotelbooking.property.repository.PropertyRepository;
import com.example.hotelbooking.property.search.SearchCriteria;
import com.example.hotelbooking.property.search.SearchFilter;

@Service
public class PropertyService {

	private final OwnerRepository owners;
	private final PropertyRepository properties;
	private final List<SearchFilter> filters;

	public PropertyService(OwnerRepository owners, PropertyRepository properties, List<SearchFilter> filters) {
		this.owners = owners;
		this.properties = properties;
		this.filters = filters;
	}

	public Owner registerOwner(String name) {
		return owners.save(new Owner(UUID.randomUUID(), name));
	}

	public Property addProperty(Property property) {
		owners.findById(property.ownerId()).orElseThrow(() -> new NotFoundException("Owner not found"));
		return properties.save(property);
	}

	public List<Property> search(SearchCriteria criteria) {
		return properties.findAll().stream()
			.filter(property -> property.roomTypes().stream()
				.anyMatch(room -> filters.stream().allMatch(filter -> filter.matches(property, room, criteria))))
			.toList();
	}

}
