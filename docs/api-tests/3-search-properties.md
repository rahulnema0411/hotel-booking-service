# GET /api/properties

Searches properties. Every filter is optional; a property matches when at least one of its room types passes all given filters. Dates hide room types that are fully booked on any night of the stay.

| # | Case | Expected | Actual | Response | Result |
|---|------|----------|--------|----------|--------|
| 1 | No filters returns every property | 200 | 200 | Palm Grove, Lake View, Sea Breeze | Pass |
| 2 | City, case-insensitive | 200 | 200 | Palm Grove, Sea Breeze | Pass |
| 3 | City and locality | 200 | 200 | Palm Grove | Pass |
| 4 | Guests: only properties with a room for 4 | 200 | 200 | Sea Breeze | Pass |
| 5 | Price range 1000-2000 per night | 200 | 200 | Palm Grove | Pass |
| 6 | Amenities: all of WIFI and POOL | 200 | 200 | Sea Breeze | Pass |
| 7 | Minimum 4 stars | 200 | 200 | Lake View, Sea Breeze | Pass |
| 8 | Dates with free rooms | 200 | 200 | Palm Grove, Sea Breeze | Pass |
| 9 | Combined filters | 200 | 200 | Sea Breeze | Pass |
| 10 | No match returns an empty list | 200 | 200 | empty list | Pass |
| 11 | checkOut before checkIn | 400 | 400 | checkOut must be after checkIn | Pass |
| 12 | Only checkIn given | 400 | 400 | checkIn and checkOut are required | Pass |
| 13 | Date not in ISO format | 400 | 400 | Bad Request | Pass |
| 14 | Unknown amenity | 400 | 400 | Bad Request | Pass |
| 15 | Booked dates hide the full room's property | 200 | 200 | empty list | Pass |

## Requests and responses

### 1. No filters returns every property

```http
GET /api/properties
```

Response `200`

```json
[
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
  },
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
  },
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
]
```

### 2. City, case-insensitive

```http
GET /api/properties?city=goa
```

Response `200`

```json
[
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
  },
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
]
```

### 3. City and locality

```http
GET /api/properties?city=Goa&locality=baga
```

Response `200`

```json
[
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
]
```

### 4. Guests: only properties with a room for 4

```http
GET /api/properties?guests=4
```

Response `200`

```json
[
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
]
```

### 5. Price range 1000-2000 per night

```http
GET /api/properties?minPrice=1000&maxPrice=2000
```

Response `200`

```json
[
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
]
```

### 6. Amenities: all of WIFI and POOL

```http
GET /api/properties?amenities=WIFI,POOL
```

Response `200`

```json
[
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
]
```

### 7. Minimum 4 stars

```http
GET /api/properties?minStars=4
```

Response `200`

```json
[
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
  },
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
]
```

### 8. Dates with free rooms

```http
GET /api/properties?city=Goa&checkIn=2026-12-20&checkOut=2026-12-22
```

Response `200`

```json
[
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
  },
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
]
```

### 9. Combined filters

```http
GET /api/properties?city=Goa&guests=2&maxPrice=3000&amenities=WIFI&minStars=4&checkIn=2026-12-20&checkOut=2026-12-22
```

Response `200`

```json
[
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
]
```

### 10. No match returns an empty list

```http
GET /api/properties?city=Mumbai
```

Response `200`

```json
[]
```

### 11. checkOut before checkIn

```http
GET /api/properties?checkIn=2026-12-22&checkOut=2026-12-20
```

Response `400`

```json
{
  "detail": "checkOut must be after checkIn",
  "status": 400,
  "title": "Bad Request"
}
```

### 12. Only checkIn given

```http
GET /api/properties?checkIn=2026-12-20
```

Response `400`

```json
{
  "detail": "checkIn and checkOut are required",
  "status": 400,
  "title": "Bad Request"
}
```

### 13. Date not in ISO format

```http
GET /api/properties?checkIn=20-12-2026&checkOut=22-12-2026
```

Response `400`

```json
{
  "timestamp": "2026-12-02T14:21:59.826Z",
  "status": 400,
  "error": "Bad Request",
  "path": "/api/properties"
}
```

### 14. Unknown amenity

```http
GET /api/properties?amenities=HELIPAD
```

Response `400`

```json
{
  "timestamp": "2026-12-02T14:21:59.828Z",
  "status": 400,
  "error": "Bad Request",
  "path": "/api/properties"
}
```

### 15. Booked dates hide the full room's property

```http
GET /api/properties?city=Goa&locality=Calangute&guests=1&maxPrice=3000&checkIn=2026-12-20&checkOut=2026-12-22
```

Response `200`

```json
[]
```
