package com.example.hotelbooking.property.repository;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Repository;

import com.example.hotelbooking.property.model.Owner;

@Repository
public class DatabaseOwnerRepository implements OwnerRepository {

	private final Map<UUID, Owner> owners = new ConcurrentHashMap<>();

	@Override
	public Owner save(Owner owner) {
		owners.put(owner.id(), owner);
		return owner;
	}

	@Override
	public Optional<Owner> findById(UUID id) {
		return Optional.ofNullable(owners.get(id));
	}

}
