# POST /api/bookings

Creates a booking in PENDING_PAYMENT. The room is held from this point; no two bookings can exceed a room type's room count on any night. Check-in can be today but not in the past.

| # | Case | Expected | Actual | Response | Result |
|---|------|----------|--------|----------|--------|
| 1 | Book the last Deluxe room for 2 nights | 201 | 201 | PENDING_PAYMENT, amount 6000 | Pass |
| 2 | Overlapping stay on the same (now full) room | 409 | 409 | Room not available for these dates | Pass |
| 3 | Back-to-back stay starting on the previous check-out day | 201 | 201 | PENDING_PAYMENT, amount 6000 | Pass |
| 4 | Two bookings fit when the room type has two rooms (1/2) | 201 | 201 | PENDING_PAYMENT, amount 6000 | Pass |
| 5 | Two bookings fit when the room type has two rooms (2/2) | 201 | 201 | PENDING_PAYMENT, amount 6000 | Pass |
| 6 | Third booking on a two-room type for the same night | 409 | 409 | Room not available for these dates | Pass |
| 7 | More guests than the room allows | 400 | 400 | This room fits at most 2 guests | Pass |
| 8 | Unknown room type | 404 | 404 | Room type not found | Pass |
| 9 | checkOut equal to checkIn | 400 | 400 | checkOut must be after checkIn | Pass |
| 10 | Check-in in the past | 400 | 400 | checkIn cannot be in the past | Pass |
| 11 | Zero guests | 400 | 400 | Bad Request | Pass |
| 12 | Missing guest name and dates | 400 | 400 | Bad Request | Pass |
| 13 | Booking that checks in today (used for the no-refund case) | 201 | 201 | PENDING_PAYMENT, amount 3000 | Pass |
| 14 | 10 concurrent requests for the last Deluxe room | 1 × 201, 9 × 409 | 1 × 201, 9 × 409 | one booking, nine Room not available for these dates | Pass |

## Requests and responses

### 1. Book the last Deluxe room for 2 nights

```http
POST /api/bookings

{
  "roomTypeId": "9f80d22f-9506-4ba8-aa37-09ff047f39ae",
  "guestName": "Asha",
  "checkIn": "2026-12-20",
  "checkOut": "2026-12-22",
  "guests": 2
}
```

Response `201`

```json
{
  "roomTypeId": "9f80d22f-9506-4ba8-aa37-09ff047f39ae",
  "guestName": "Asha",
  "stay": {
    "checkIn": "2026-12-20",
    "checkOut": "2026-12-22"
  },
  "guests": 2,
  "amount": 6000,
  "id": "531cbd31-e579-42cd-af49-7ac714a15c6c",
  "status": "PENDING_PAYMENT"
}
```

### 2. Overlapping stay on the same (now full) room

```http
POST /api/bookings

{
  "roomTypeId": "9f80d22f-9506-4ba8-aa37-09ff047f39ae",
  "guestName": "Vikram",
  "checkIn": "2026-12-21",
  "checkOut": "2026-12-23",
  "guests": 1
}
```

Response `409`

```json
{
  "detail": "Room not available for these dates",
  "status": 409,
  "title": "Conflict"
}
```

### 3. Back-to-back stay starting on the previous check-out day

```http
POST /api/bookings

{
  "roomTypeId": "9f80d22f-9506-4ba8-aa37-09ff047f39ae",
  "guestName": "Vikram",
  "checkIn": "2026-12-22",
  "checkOut": "2026-12-24",
  "guests": 1
}
```

Response `201`

```json
{
  "roomTypeId": "9f80d22f-9506-4ba8-aa37-09ff047f39ae",
  "guestName": "Vikram",
  "stay": {
    "checkIn": "2026-12-22",
    "checkOut": "2026-12-24"
  },
  "guests": 1,
  "amount": 6000,
  "id": "d1ce711f-c02e-48b7-91c1-2e540225e662",
  "status": "PENDING_PAYMENT"
}
```

### 4. Two bookings fit when the room type has two rooms (1/2)

```http
POST /api/bookings

{
  "roomTypeId": "80864891-b23c-4af4-a815-20e25c069967",
  "guestName": "Neha",
  "checkIn": "2026-12-20",
  "checkOut": "2026-12-21",
  "guests": 4
}
```

Response `201`

```json
{
  "roomTypeId": "80864891-b23c-4af4-a815-20e25c069967",
  "guestName": "Neha",
  "stay": {
    "checkIn": "2026-12-20",
    "checkOut": "2026-12-21"
  },
  "guests": 4,
  "amount": 6000,
  "id": "e7b9459f-f725-4c36-a546-f3f5250e7d76",
  "status": "PENDING_PAYMENT"
}
```

### 5. Two bookings fit when the room type has two rooms (2/2)

```http
POST /api/bookings

{
  "roomTypeId": "80864891-b23c-4af4-a815-20e25c069967",
  "guestName": "Kabir",
  "checkIn": "2026-12-20",
  "checkOut": "2026-12-21",
  "guests": 3
}
```

Response `201`

```json
{
  "roomTypeId": "80864891-b23c-4af4-a815-20e25c069967",
  "guestName": "Kabir",
  "stay": {
    "checkIn": "2026-12-20",
    "checkOut": "2026-12-21"
  },
  "guests": 3,
  "amount": 6000,
  "id": "a202d015-2e6a-4c16-a4be-5da38e02e281",
  "status": "PENDING_PAYMENT"
}
```

### 6. Third booking on a two-room type for the same night

```http
POST /api/bookings

{
  "roomTypeId": "80864891-b23c-4af4-a815-20e25c069967",
  "guestName": "Isha",
  "checkIn": "2026-12-20",
  "checkOut": "2026-12-21",
  "guests": 2
}
```

Response `409`

```json
{
  "detail": "Room not available for these dates",
  "status": 409,
  "title": "Conflict"
}
```

### 7. More guests than the room allows

```http
POST /api/bookings

{
  "roomTypeId": "e98d76e5-e78e-4157-a5ee-99bb2d8849b2",
  "guestName": "Asha",
  "checkIn": "2026-12-20",
  "checkOut": "2026-12-22",
  "guests": 3
}
```

Response `400`

```json
{
  "detail": "This room fits at most 2 guests",
  "status": 400,
  "title": "Bad Request"
}
```

### 8. Unknown room type

```http
POST /api/bookings

{
  "roomTypeId": "00000000-0000-0000-0000-000000000000",
  "guestName": "Asha",
  "checkIn": "2026-12-20",
  "checkOut": "2026-12-22",
  "guests": 1
}
```

Response `404`

```json
{
  "detail": "Room type not found",
  "status": 404,
  "title": "Not Found"
}
```

### 9. checkOut equal to checkIn

```http
POST /api/bookings

{
  "roomTypeId": "e98d76e5-e78e-4157-a5ee-99bb2d8849b2",
  "guestName": "Asha",
  "checkIn": "2026-12-20",
  "checkOut": "2026-12-20",
  "guests": 1
}
```

Response `400`

```json
{
  "detail": "checkOut must be after checkIn",
  "status": 400,
  "title": "Bad Request"
}
```

### 10. Check-in in the past

```http
POST /api/bookings

{
  "roomTypeId": "e98d76e5-e78e-4157-a5ee-99bb2d8849b2",
  "guestName": "Asha",
  "checkIn": "2026-12-01",
  "checkOut": "2026-12-03",
  "guests": 1
}
```

Response `400`

```json
{
  "detail": "checkIn cannot be in the past",
  "status": 400,
  "title": "Bad Request"
}
```

### 11. Zero guests

```http
POST /api/bookings

{
  "roomTypeId": "e98d76e5-e78e-4157-a5ee-99bb2d8849b2",
  "guestName": "Asha",
  "checkIn": "2026-12-20",
  "checkOut": "2026-12-22",
  "guests": 0
}
```

Response `400`

```json
{
  "timestamp": "2026-12-02T14:21:59.848Z",
  "status": 400,
  "error": "Bad Request",
  "path": "/api/bookings"
}
```

### 12. Missing guest name and dates

```http
POST /api/bookings

{
  "roomTypeId": "e98d76e5-e78e-4157-a5ee-99bb2d8849b2",
  "guests": 1
}
```

Response `400`

```json
{
  "timestamp": "2026-12-02T14:21:59.851Z",
  "status": 400,
  "error": "Bad Request",
  "path": "/api/bookings"
}
```

### 13. Booking that checks in today (used for the no-refund case)

```http
POST /api/bookings

{
  "roomTypeId": "e98d76e5-e78e-4157-a5ee-99bb2d8849b2",
  "guestName": "Rohan",
  "checkIn": "2026-12-02",
  "checkOut": "2026-12-04",
  "guests": 2
}
```

Response `201`

```json
{
  "roomTypeId": "e98d76e5-e78e-4157-a5ee-99bb2d8849b2",
  "guestName": "Rohan",
  "stay": {
    "checkIn": "2026-12-02",
    "checkOut": "2026-12-04"
  },
  "guests": 2,
  "amount": 3000,
  "id": "1cbe30d0-19df-4944-a098-db15c74879ca",
  "status": "PENDING_PAYMENT"
}
```

### 14. 10 concurrent requests for the last Deluxe room

Ten identical `POST /api/bookings` requests for the Deluxe room (one room), 2027-01-10 to 2027-01-12, sent in parallel.

Status codes received: 1 × 201, 9 × 409
