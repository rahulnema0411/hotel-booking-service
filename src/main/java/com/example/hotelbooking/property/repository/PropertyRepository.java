package com.example.hotelbooking.property.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.example.hotelbooking.property.model.Property;
import com.example.hotelbooking.property.model.Property.RoomType;

public interface PropertyRepository {

	Property save(Property property);

	List<Property> findAll();

	Optional<RoomType> findRoomType(UUID roomTypeId);

}
