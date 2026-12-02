# Hotel Booking Service

Backend for onboarding hotels, searching them, booking a room, paying and cancelling. Spring Boot, Java 17+.

## Running it

```bash
./mvnw test
./mvnw spring-boot:run
```

The app runs on port 8080. A full walkthrough:

```bash
curl -X POST localhost:8080/api/owners -H 'Content-Type: application/json' -d '{"name":"Taj Group"}'

curl -X POST localhost:8080/api/owners/{ownerId}/properties -H 'Content-Type: application/json' -d '{
  "name":"Taj Goa","city":"Goa","locality":"Candolim","starRating":5,"amenities":["WIFI","POOL"],
  "roomTypes":[{"name":"Suite","maxGuests":2,"totalRooms":3,"pricePerNight":5000}]}'

curl 'localhost:8080/api/properties?city=Goa&checkIn=2026-12-20&checkOut=2026-12-22&guests=2&amenities=POOL'

curl -X POST localhost:8080/api/bookings -H 'Content-Type: application/json' -d '{
  "roomTypeId":"{roomTypeId}","guestName":"Asha","checkIn":"2026-12-20","checkOut":"2026-12-22","guests":2}'

curl -X POST localhost:8080/api/bookings/{bookingId}/payments -H 'Content-Type: application/json' -d '{"method":"UPI"}'

curl -X POST localhost:8080/api/bookings/{bookingId}/cancellation
```

Search also accepts `locality`, `minPrice`, `maxPrice` and `minStars`. Errors are returned as problem details: 400 for bad input, 404 for unknown ids, 409 when a room is taken or a booking is in the wrong state.

## Design

The code is split into three packages: `property` (owners, properties, search), `booking` (availability, bookings, cancellation) and `payment`. Dependencies only go `payment → booking → property`. Inside each one the service sits at the top, with `web`, `model` and `repository` sub-packages (plus `search` in property and `processor` in payment).

Tables:

```
owner             id, name
property          id, owner_id, name, city, locality, star_rating
property_amenity  property_id, amenity
room_type         id, property_id, name, max_guests, total_rooms, price_per_night
booking           id, room_type_id, guest_name, check_in, check_out, num_guests, amount, status
```

The database is simulated with in-memory maps (`Database*Repository`). The services only see the repository interfaces, so a real database can be swapped in.

Some decisions worth calling out:

- **Standalone vs chain.** An owner owns one or many properties. A standalone hotel is just an owner with one property, so there's a single code path.
- **Search filters.** Each criterion is a `SearchFilter` bean (see `SearchFilters`). A property matches when one of its room types passes every filter. A new filter is one more `@Bean`. Availability is also a filter.
- **No inventory table.** Availability is derived from bookings: for each night of the stay, active bookings must be fewer than `totalRooms`. Cancelled bookings don't count, so cancelling frees the room automatically.
- **Double booking.** The availability check and the insert run under a lock per room type, so two requests can't both take the last room. There's a test that fires 20 concurrent requests at one room.
- **Booking states.** `PENDING_PAYMENT → CONFIRMED → CANCELLED`, and a pending booking can also be cancelled directly. Anything else is rejected with a 409.
- **Payments.** Card, UPI and wallet sit behind `PaymentProcessor` and are mocked. A successful charge confirms the booking. A failed one leaves it pending so the guest can retry.
- **Refunds.** `RefundPolicy` is an interface. The default gives a full refund if you cancel before check-in and nothing after. An unpaid booking gets no refund.

## Assumptions

- One booking is one room.
- Check-out day is not a night of the stay, so back-to-back bookings are fine.
- Everything is in INR.
- A pending booking holds the room until it's paid or cancelled.
- No auth. Guests are just a name.

## With more time

- A real database, with a per-night inventory table and a conditional update instead of the in-process lock.
- Expire unpaid bookings after a few minutes.
- Idempotency keys on payments.
- Pluggable pricing (weekends, seasons, demand).
- OpenAPI docs and controller tests.
