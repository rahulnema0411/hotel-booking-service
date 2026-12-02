package com.example.hotelbooking.property.search;

import com.example.hotelbooking.property.model.Property;
import com.example.hotelbooking.property.model.Property.RoomType;
import com.example.hotelbooking.property.model.SearchCriteria;

@FunctionalInterface
public interface SearchFilter {

	boolean matches(Property property, RoomType roomType, SearchCriteria criteria);

}
