# POST /api/bookings/{bookingId}/payments

Pays for a PENDING_PAYMENT booking through the processor for the chosen method. Every charge is stored as a payment with the processor reference; the response carries its `paymentId`. A successful charge confirms the booking.

| # | Case | Expected | Actual | Response | Result |
|---|------|----------|--------|----------|--------|
| 1 | Pay by UPI confirms the booking | 201 | 201 | charged, booking CONFIRMED | Pass |
| 2 | Pay an already confirmed booking | 409 | 409 | Booking is CONFIRMED | Pass |
| 3 | Pay by CARD | 201 | 201 | charged, booking CONFIRMED | Pass |
| 4 | Pay by WALLET | 201 | 201 | charged, booking CONFIRMED | Pass |
| 5 | Pay the booking that checks in today | 201 | 201 | charged, booking CONFIRMED | Pass |
| 6 | Unsupported method | 400 | 400 | Bad Request | Pass |
| 7 | Missing method | 400 | 400 | Bad Request | Pass |
| 8 | Unknown booking | 404 | 404 | Booking not found | Pass |

## Requests and responses

### 1. Pay by UPI confirms the booking

```http
POST /api/bookings/531cbd31-e579-42cd-af49-7ac714a15c6c/payments

{
  "method": "UPI"
}
```

Response `201`

```json
{
  "paymentId": "476b97dc-05f2-4e41-b933-4415a4c77359",
  "bookingId": "531cbd31-e579-42cd-af49-7ac714a15c6c",
  "method": "UPI",
  "successful": true,
  "reference": "upi-f83e71b1-4de6-456f-8a77-5e6510589e77",
  "bookingStatus": "CONFIRMED"
}
```

### 2. Pay an already confirmed booking

```http
POST /api/bookings/531cbd31-e579-42cd-af49-7ac714a15c6c/payments

{
  "method": "UPI"
}
```

Response `409`

```json
{
  "detail": "Booking is CONFIRMED",
  "status": 409,
  "title": "Conflict"
}
```

### 3. Pay by CARD

```http
POST /api/bookings/d1ce711f-c02e-48b7-91c1-2e540225e662/payments

{
  "method": "CARD"
}
```

Response `201`

```json
{
  "paymentId": "f2b77e90-aca2-47d2-9dc8-687ec520f372",
  "bookingId": "d1ce711f-c02e-48b7-91c1-2e540225e662",
  "method": "CARD",
  "successful": true,
  "reference": "card-8f634eae-ecb9-45ea-badc-871c4073bcf3",
  "bookingStatus": "CONFIRMED"
}
```

### 4. Pay by WALLET

```http
POST /api/bookings/e7b9459f-f725-4c36-a546-f3f5250e7d76/payments

{
  "method": "WALLET"
}
```

Response `201`

```json
{
  "paymentId": "96fab56a-f9fc-4db6-b10c-1f219066916c",
  "bookingId": "e7b9459f-f725-4c36-a546-f3f5250e7d76",
  "method": "WALLET",
  "successful": true,
  "reference": "wallet-8d82dc92-4704-4a4e-8f9d-89975c7c98b8",
  "bookingStatus": "CONFIRMED"
}
```

### 5. Pay the booking that checks in today

```http
POST /api/bookings/1cbe30d0-19df-4944-a098-db15c74879ca/payments

{
  "method": "UPI"
}
```

Response `201`

```json
{
  "paymentId": "0f9a7df8-3403-4da6-864b-7a9a8f5f8d09",
  "bookingId": "1cbe30d0-19df-4944-a098-db15c74879ca",
  "method": "UPI",
  "successful": true,
  "reference": "upi-3f3d1ce1-3e41-425b-8723-f0d0eb5fb6c5",
  "bookingStatus": "CONFIRMED"
}
```

### 6. Unsupported method

```http
POST /api/bookings/a202d015-2e6a-4c16-a4be-5da38e02e281/payments

{
  "method": "CASH"
}
```

Response `400`

```json
{
  "timestamp": "2026-12-02T14:21:59.867Z",
  "status": 400,
  "error": "Bad Request",
  "path": "/api/bookings/a202d015-2e6a-4c16-a4be-5da38e02e281/payments"
}
```

### 7. Missing method

```http
POST /api/bookings/a202d015-2e6a-4c16-a4be-5da38e02e281/payments

{}
```

Response `400`

```json
{
  "timestamp": "2026-12-02T14:21:59.868Z",
  "status": 400,
  "error": "Bad Request",
  "path": "/api/bookings/a202d015-2e6a-4c16-a4be-5da38e02e281/payments"
}
```

### 8. Unknown booking

```http
POST /api/bookings/00000000-0000-0000-0000-000000000000/payments

{
  "method": "UPI"
}
```

Response `404`

```json
{
  "detail": "Booking not found",
  "status": 404,
  "title": "Not Found"
}
```
