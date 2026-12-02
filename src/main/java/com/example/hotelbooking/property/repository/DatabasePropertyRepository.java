package com.example.hotelbooking.property.repository;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Repository;

import com.example.hotelbooking.property.model.Property;
import com.example.hotelbooking.property.model.Property.RoomType;

@Repository
public class DatabasePropertyRepository implements PropertyRepository {

	private final Map<UUID, Property> properties = new ConcurrentHashMap<>();

	@Override
	public Property save(Property property) {
		properties.put(property.id(), property);
		return property;
	}

	@Override
	public List<Property> findAll() {
		return List.copyOf(properties.values());
	}

	@Override
	public Optional<RoomType> findRoomType(UUID roomTypeId) {
		return properties.values().stream()
			.flatMap(property -> property.roomTypes().stream())
			.filter(roomType -> roomType.id().equals(roomTypeId))
			.findFirst();
	}

}
