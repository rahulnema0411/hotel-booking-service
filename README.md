# Hotel Booking

A small backend for the Rupeek hotel booking exercise. Owners list their properties, guests search and book a room, pay for it, and can cancel. Spring Boot, Java 17 or newer.

## Run

```bash
./mvnw test
./mvnw spring-boot:run
```

It starts on port 8080. The API:

```
POST /api/owners
POST /api/owners/{ownerId}/properties
GET  /api/properties
POST /api/bookings
POST /api/bookings/{bookingId}/payments
POST /api/bookings/{bookingId}/cancellation
```

## Trying it out

Create an owner. The response has the owner's `id`.

```bash
curl -X POST localhost:8080/api/owners \
  -H 'Content-Type: application/json' \
  -d '{ "name": "Taj Group" }'
```

Add a property under that owner. Note the room type `id` in the response; you need it to book.

```bash
curl -X POST localhost:8080/api/owners/{ownerId}/properties \
  -H 'Content-Type: application/json' \
  -d '{
        "name": "Taj Goa",
        "city": "Goa",
        "locality": "Candolim",
        "starRating": 5,
        "amenities": ["WIFI", "POOL"],
        "roomTypes": [
          { "name": "Suite", "maxGuests": 2, "totalRooms": 3, "pricePerNight": 5000 }
        ]
      }'
```

Search. Every parameter is optional. Besides the ones below there's `locality`, `minPrice`, `maxPrice` and `minStars`. If you pass dates, rooms that are full on any of those nights are left out.

```bash
curl -G localhost:8080/api/properties \
  -d city=Goa \
  -d checkIn=2026-12-20 \
  -d checkOut=2026-12-22 \
  -d guests=2 \
  -d amenities=POOL
```

Book. The booking starts out as `PENDING_PAYMENT`.

```bash
curl -X POST localhost:8080/api/bookings \
  -H 'Content-Type: application/json' \
  -d '{
        "roomTypeId": "{roomTypeId}",
        "guestName": "Asha",
        "checkIn": "2026-12-20",
        "checkOut": "2026-12-22",
        "guests": 2
      }'
```

Pay with `CARD`, `UPI` or `WALLET`. If the payment goes through, the booking is `CONFIRMED`.

```bash
curl -X POST localhost:8080/api/bookings/{bookingId}/payments \
  -H 'Content-Type: application/json' \
  -d '{ "method": "UPI" }'
```

Cancel. The response tells you how much gets refunded.

```bash
curl -X POST localhost:8080/api/bookings/{bookingId}/cancellation
```

Bad input, including a check-in in the past, gives a 400, an unknown id gives a 404, and a 409 means the room is taken or the booking is in the wrong state for what you asked.

I ran every endpoint against the app with valid and invalid input. The cases and the actual responses are in [docs/api-tests](docs/api-tests).

## How it's put together

There are three packages: `property`, `booking` and `payment`. Payment depends on booking, and booking depends on property; nothing points back the other way. Each package has its service at the top level, with the controller in `web`, the domain classes in `model` and storage in `repository`. Search criteria and filters live in `property/search`, the refund policy and the refund contract in `booking/refund`, and the payment processors in `payment/processor`. Things all three share (`DateRange`, the app's exceptions and the HTTP error mapping) are in `common`.

The tables, if this were on a real database:

```
owner             id, name
property          id, owner_id, name, city, locality, star_rating
property_amenity  property_id, amenity
room_type         id, property_id, name, max_guests, total_rooms, price_per_night
booking           id, room_type_id, guest_name, check_in, check_out, num_guests, amount, status
payment           id, booking_id, method, amount, status, charge_reference, refunded_amount, refund_reference
```

For now the database is simulated with maps (`Database*Repository`). The services only use the repository interfaces, so swapping in a real one shouldn't touch them.

A few choices I made:

An owner can have any number of properties. A standalone hotel is just an owner with one, so there's no separate code path for it.

Each search criterion is its own `SearchFilter` bean (see `SearchFilters`). A property shows up if at least one of its room types passes all of them. Adding a filter means adding one more bean. Availability is a filter too.

There's no inventory table. Availability is worked out from the bookings themselves: on every night of the stay, the active bookings for that room type have to be fewer than `totalRooms`. Cancelled bookings aren't counted, so cancelling frees the room without any extra step.

To avoid double booking, the availability check and the save run under a lock per room type, so two requests can't both get the last room. `BookingServiceTest` fires 20 threads at a single room to check this. Paying and cancelling lock the booking itself. These locks only work inside one running instance. They also depend on the simulated database handing back the same object for a given id. With a real database and several instances, the check would move into a transaction that either row-locks the room type (`SELECT ... FOR UPDATE`) or uses a version column.

A booking goes from `PENDING_PAYMENT` to `CONFIRMED` to `CANCELLED`. A pending booking can also be cancelled straight away. Anything else returns a 409.

Card, UPI and wallet each implement `PaymentProcessor`, and all three are mocks. Every charge attempt is saved as a `Payment` with the processor's reference, including failed ones. A failed charge leaves the booking pending, so the guest can try again.

Payment never changes a booking itself; it asks `BookingService` to confirm it. The charge happens outside any lock, so if the booking was cancelled or paid by someone else while the charge was in flight, the confirm fails, the charge is refunded through the same processor, and the request gets a 409.

`RefundPolicy` is an interface. The one wired in now refunds everything if you cancel before the check-in day and nothing after that. If the booking was never paid, there's nothing to refund. The refund goes back through the processor that took the payment, and the `Payment` is marked `REFUNDED` with the refund reference. The booking package only knows a `RefundIssuer` interface, which the payment package implements, so the dependency still points from payment to booking. The refund is issued before the booking is cancelled, so if the refund fails the booking stays as it was.

Errors are the app's own exceptions (`NotFoundException`, `InvalidInputException`, `RoomUnavailableException`, `InvalidStateException`), so a stray `IllegalStateException` from a library can't turn into a misleading 409.

## Assumptions

- One booking is for one room.
- The check-out day isn't counted as a night, so back-to-back stays are fine.
- Check-in can be today but not in the past.
- Prices are in INR.
- A pending booking holds the room until it's paid or cancelled.
- No auth; a guest is just a name.

## If I had more time

- A real database with a per-night inventory table, using a conditional update instead of the in-process lock.
- Expire unpaid bookings after a few minutes.
- Idempotency keys on payments.
- Pricing rules for weekends and seasons.
- OpenAPI docs.
- Return validation errors with a message that says which field was wrong. Right now they come back as Spring's default 400 body.
