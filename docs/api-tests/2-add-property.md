# POST /api/owners/{ownerId}/properties

Adds a property with its room types to an existing owner.

| # | Case | Expected | Actual | Response | Result |
|---|------|----------|--------|----------|--------|
| 1 | Add a property with two room types | 201 | 201 | Sea Breeze, 2 room type(s) | Pass |
| 2 | Same owner adds a second property (multi-property owner) | 201 | 201 | Palm Grove, 1 room type(s) | Pass |
| 3 | Standalone owner adds their only property, amenities omitted | 201 | 201 | Lake View, 1 room type(s) | Pass |
| 4 | Unknown owner | 404 | 404 | Owner not found | Pass |
| 5 | Owner id is not a UUID | 400 | 400 | Bad Request | Pass |
| 6 | Star rating above 5 | 400 | 400 | starRating must be between 1 and 5 | Pass |
| 7 | No room types | 400 | 400 | Bad Request | Pass |
| 8 | Blank city | 400 | 400 | Bad Request | Pass |
| 9 | Room type with zero rooms | 400 | 400 | maxGuests and totalRooms must be at least 1 | Pass |
| 10 | Room type with negative price | 400 | 400 | pricePerNight must be positive | Pass |
| 11 | Unknown amenity | 400 | 400 | Bad Request | Pass |

## Requests and responses

### 1. Add a property with two room types

```http
POST /api/owners/9f62c06f-3969-401b-8c7d-f4ff8b7e1574/properties

{
  "name": "Sea Breeze",
  "city": "Goa",
  "locality": "Calangute",
  "starRating": 4,
  "amenities": [
    "WIFI",
    "POOL"
  ],
  "roomTypes": [
    {
      "name": "Deluxe",
      "maxGuests": 2,
      "totalRooms": 1,
      "pricePerNight": 3000
    },
    {
      "name": "Family Suite",
      "maxGuests": 4,
      "totalRooms": 2,
      "pricePerNight": 6000
    }
  ]
}
```

Response `201`

```json
{
  "id": "dd2fbb7a-8819-4fd7-be07-5270de4deaca",
  "ownerId": "9f62c06f-3969-401b-8c7d-f4ff8b7e1574",
  "name": "Sea Breeze",
  "city": "Goa",
  "locality": "Calangute",
  "starRating": 4,
  "amenities": [
    "WIFI",
    "POOL"
  ],
  "roomTypes": [
    {
      "id": "9f80d22f-9506-4ba8-aa37-09ff047f39ae",
      "name": "Deluxe",
      "maxGuests": 2,
      "totalRooms": 1,
      "pricePerNight": 3000
    },
    {
      "id": "80864891-b23c-4af4-a815-20e25c069967",
      "name": "Family Suite",
      "maxGuests": 4,
      "totalRooms": 2,
      "pricePerNight": 6000
    }
  ]
}
```

### 2. Same owner adds a second property (multi-property owner)

```http
POST /api/owners/9f62c06f-3969-401b-8c7d-f4ff8b7e1574/properties

{
  "name": "Palm Grove",
  "city": "Goa",
  "locality": "Baga",
  "starRating": 3,
  "amenities": [
    "WIFI",
    "PARKING"
  ],
  "roomTypes": [
    {
      "name": "Standard",
      "maxGuests": 2,
      "totalRooms": 3,
      "pricePerNight": 1500
    }
  ]
}
```

Response `201`

```json
{
  "id": "6b541438-75c8-4932-a955-00a1ffcac228",
  "ownerId": "9f62c06f-3969-401b-8c7d-f4ff8b7e1574",
  "name": "Palm Grove",
  "city": "Goa",
  "locality": "Baga",
  "starRating": 3,
  "amenities": [
    "WIFI",
    "PARKING"
  ],
  "roomTypes": [
    {
      "id": "e98d76e5-e78e-4157-a5ee-99bb2d8849b2",
      "name": "Standard",
      "maxGuests": 2,
      "totalRooms": 3,
      "pricePerNight": 1500
    }
  ]
}
```

### 3. Standalone owner adds their only property, amenities omitted

```http
POST /api/owners/bdf89aa6-d519-4e8e-abf8-ecab11a685d4/properties

{
  "name": "Lake View",
  "city": "Udaipur",
  "locality": "Pichola",
  "starRating": 5,
  "roomTypes": [
    {
      "name": "Heritage",
      "maxGuests": 3,
      "totalRooms": 1,
      "pricePerNight": 9000
    }
  ]
}
```

Response `201`

```json
{
  "id": "4a56b535-1a93-4434-8461-15e133a631aa",
  "ownerId": "bdf89aa6-d519-4e8e-abf8-ecab11a685d4",
  "name": "Lake View",
  "city": "Udaipur",
  "locality": "Pichola",
  "starRating": 5,
  "amenities": [],
  "roomTypes": [
    {
      "id": "05463f90-2be2-4105-ac3a-631c1e614028",
      "name": "Heritage",
      "maxGuests": 3,
      "totalRooms": 1,
      "pricePerNight": 9000
    }
  ]
}
```

### 4. Unknown owner

```http
POST /api/owners/00000000-0000-0000-0000-000000000000/properties

{
  "name": "Ghost Inn",
  "city": "Goa",
  "locality": "Baga",
  "starRating": 3,
  "roomTypes": [
    {
      "name": "Standard",
      "maxGuests": 2,
      "totalRooms": 1,
      "pricePerNight": 1000
    }
  ]
}
```

Response `404`

```json
{
  "detail": "Owner not found",
  "status": 404,
  "title": "Not Found"
}
```

### 5. Owner id is not a UUID

```http
POST /api/owners/abc/properties

{
  "name": "Ghost Inn",
  "city": "Goa",
  "locality": "Baga",
  "starRating": 3,
  "roomTypes": [
    {
      "name": "Standard",
      "maxGuests": 2,
      "totalRooms": 1,
      "pricePerNight": 1000
    }
  ]
}
```

Response `400`

```json
{
  "timestamp": "2026-12-02T14:21:59.795Z",
  "status": 400,
  "error": "Bad Request",
  "path": "/api/owners/abc/properties"
}
```

### 6. Star rating above 5

```http
POST /api/owners/9f62c06f-3969-401b-8c7d-f4ff8b7e1574/properties

{
  "name": "Too Good",
  "city": "Goa",
  "locality": "Baga",
  "starRating": 6,
  "roomTypes": [
    {
      "name": "Standard",
      "maxGuests": 2,
      "totalRooms": 1,
      "pricePerNight": 1000
    }
  ]
}
```

Response `400`

```json
{
  "detail": "starRating must be between 1 and 5",
  "status": 400,
  "title": "Bad Request"
}
```

### 7. No room types

```http
POST /api/owners/9f62c06f-3969-401b-8c7d-f4ff8b7e1574/properties

{
  "name": "Empty",
  "city": "Goa",
  "locality": "Baga",
  "starRating": 3,
  "roomTypes": []
}
```

Response `400`

```json
{
  "timestamp": "2026-12-02T14:21:59.799Z",
  "status": 400,
  "error": "Bad Request",
  "path": "/api/owners/9f62c06f-3969-401b-8c7d-f4ff8b7e1574/properties"
}
```

### 8. Blank city

```http
POST /api/owners/9f62c06f-3969-401b-8c7d-f4ff8b7e1574/properties

{
  "name": "Nowhere",
  "city": "",
  "locality": "Baga",
  "starRating": 3,
  "roomTypes": [
    {
      "name": "Standard",
      "maxGuests": 2,
      "totalRooms": 1,
      "pricePerNight": 1000
    }
  ]
}
```

Response `400`

```json
{
  "timestamp": "2026-12-02T14:21:59.800Z",
  "status": 400,
  "error": "Bad Request",
  "path": "/api/owners/9f62c06f-3969-401b-8c7d-f4ff8b7e1574/properties"
}
```

### 9. Room type with zero rooms

```http
POST /api/owners/9f62c06f-3969-401b-8c7d-f4ff8b7e1574/properties

{
  "name": "Zero",
  "city": "Goa",
  "locality": "Baga",
  "starRating": 3,
  "roomTypes": [
    {
      "name": "Standard",
      "maxGuests": 2,
      "totalRooms": 0,
      "pricePerNight": 1000
    }
  ]
}
```

Response `400`

```json
{
  "detail": "maxGuests and totalRooms must be at least 1",
  "status": 400,
  "title": "Bad Request"
}
```

### 10. Room type with negative price

```http
POST /api/owners/9f62c06f-3969-401b-8c7d-f4ff8b7e1574/properties

{
  "name": "Cheap",
  "city": "Goa",
  "locality": "Baga",
  "starRating": 3,
  "roomTypes": [
    {
      "name": "Standard",
      "maxGuests": 2,
      "totalRooms": 1,
      "pricePerNight": -5
    }
  ]
}
```

Response `400`

```json
{
  "detail": "pricePerNight must be positive",
  "status": 400,
  "title": "Bad Request"
}
```

### 11. Unknown amenity

```http
POST /api/owners/9f62c06f-3969-401b-8c7d-f4ff8b7e1574/properties

{
  "name": "Odd",
  "city": "Goa",
  "locality": "Baga",
  "starRating": 3,
  "amenities": [
    "HELIPAD"
  ],
  "roomTypes": [
    {
      "name": "Standard",
      "maxGuests": 2,
      "totalRooms": 1,
      "pricePerNight": 1000
    }
  ]
}
```

Response `400`

```json
{
  "timestamp": "2026-12-02T14:21:59.804Z",
  "status": 400,
  "error": "Bad Request",
  "path": "/api/owners/9f62c06f-3969-401b-8c7d-f4ff8b7e1574/properties"
}
```
