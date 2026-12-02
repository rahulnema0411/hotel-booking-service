# POST /api/bookings/{bookingId}/cancellation

Cancels a booking and releases its room. The refund comes from the configured refund policy: full refund for a paid booking cancelled before the check-in day, otherwise nothing. A refund is paid back through the processor that took the payment, before the booking is cancelled.

| # | Case | Expected | Actual | Response | Result |
|---|------|----------|--------|----------|--------|
| 1 | Cancel a paid booking before check-in: full refund | 200 | 200 | CANCELLED, refund 6000 | Pass |
| 2 | Cancel a paid booking on the check-in day: no refund | 200 | 200 | CANCELLED, refund 0 | Pass |
| 3 | Cancel an unpaid booking: nothing to refund | 200 | 200 | CANCELLED, refund 0 | Pass |
| 4 | Cancel the same booking twice | 409 | 409 | Booking is already cancelled | Pass |
| 5 | Unknown booking | 404 | 404 | Booking not found | Pass |
| 6 | Cancelling released the room: the same dates can be booked again | 201 | 201 | PENDING_PAYMENT, amount 6000 | Pass |
| 7 | Pay a cancelled booking | 409 | 409 | Booking is CANCELLED | Pass |

## Requests and responses

### 1. Cancel a paid booking before check-in: full refund

```http
POST /api/bookings/531cbd31-e579-42cd-af49-7ac714a15c6c/cancellation
```

Response `200`

```json
{
  "bookingId": "531cbd31-e579-42cd-af49-7ac714a15c6c",
  "status": "CANCELLED",
  "refundAmount": 6000
}
```

### 2. Cancel a paid booking on the check-in day: no refund

```http
POST /api/bookings/1cbe30d0-19df-4944-a098-db15c74879ca/cancellation
```

Response `200`

```json
{
  "bookingId": "1cbe30d0-19df-4944-a098-db15c74879ca",
  "status": "CANCELLED",
  "refundAmount": 0
}
```

### 3. Cancel an unpaid booking: nothing to refund

```http
POST /api/bookings/a202d015-2e6a-4c16-a4be-5da38e02e281/cancellation
```

Response `200`

```json
{
  "bookingId": "a202d015-2e6a-4c16-a4be-5da38e02e281",
  "status": "CANCELLED",
  "refundAmount": 0
}
```

### 4. Cancel the same booking twice

```http
POST /api/bookings/531cbd31-e579-42cd-af49-7ac714a15c6c/cancellation
```

Response `409`

```json
{
  "detail": "Booking is already cancelled",
  "status": 409,
  "title": "Conflict"
}
```

### 5. Unknown booking

```http
POST /api/bookings/00000000-0000-0000-0000-000000000000/cancellation
```

Response `404`

```json
{
  "detail": "Booking not found",
  "status": 404,
  "title": "Not Found"
}
```

### 6. Cancelling released the room: the same dates can be booked again

```http
POST /api/bookings

{
  "roomTypeId": "9f80d22f-9506-4ba8-aa37-09ff047f39ae",
  "guestName": "Vikram",
  "checkIn": "2026-12-20",
  "checkOut": "2026-12-22",
  "guests": 2
}
```

Response `201`

```json
{
  "roomTypeId": "9f80d22f-9506-4ba8-aa37-09ff047f39ae",
  "guestName": "Vikram",
  "stay": {
    "checkIn": "2026-12-20",
    "checkOut": "2026-12-22"
  },
  "guests": 2,
  "amount": 6000,
  "id": "a7bd6080-7820-4261-b20a-3f537b9a8643",
  "status": "PENDING_PAYMENT"
}
```

### 7. Pay a cancelled booking

```http
POST /api/bookings/a202d015-2e6a-4c16-a4be-5da38e02e281/payments

{
  "method": "UPI"
}
```

Response `409`

```json
{
  "detail": "Booking is CANCELLED",
  "status": 409,
  "title": "Conflict"
}
```
