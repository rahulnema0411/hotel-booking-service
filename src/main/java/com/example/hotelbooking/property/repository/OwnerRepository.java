package com.example.hotelbooking.property.repository;

import java.util.Optional;
import java.util.UUID;

import com.example.hotelbooking.property.model.Owner;

public interface OwnerRepository {

	Owner save(Owner owner);

	Optional<Owner> findById(UUID id);

}
