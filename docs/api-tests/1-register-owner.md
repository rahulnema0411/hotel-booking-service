# POST /api/owners

Registers an owner. A standalone property is just an owner with one property.

| # | Case | Expected | Actual | Response | Result |
|---|------|----------|--------|----------|--------|
| 1 | Register an owner | 201 | 201 | Ravi Kumar | Pass |
| 2 | Register a second owner | 201 | 201 | Meera Shah | Pass |
| 3 | Blank name | 400 | 400 | Bad Request | Pass |
| 4 | Missing name | 400 | 400 | Bad Request | Pass |
| 5 | Malformed JSON | 400 | 400 | Bad Request | Pass |

## Requests and responses

### 1. Register an owner

```http
POST /api/owners

{
  "name": "Ravi Kumar"
}
```

Response `201`

```json
{
  "id": "9f62c06f-3969-401b-8c7d-f4ff8b7e1574",
  "name": "Ravi Kumar"
}
```

### 2. Register a second owner

```http
POST /api/owners

{
  "name": "Meera Shah"
}
```

Response `201`

```json
{
  "id": "bdf89aa6-d519-4e8e-abf8-ecab11a685d4",
  "name": "Meera Shah"
}
```

### 3. Blank name

```http
POST /api/owners

{
  "name": "  "
}
```

Response `400`

```json
{
  "timestamp": "2026-12-02T14:21:59.761Z",
  "status": 400,
  "error": "Bad Request",
  "path": "/api/owners"
}
```

### 4. Missing name

```http
POST /api/owners

{}
```

Response `400`

```json
{
  "timestamp": "2026-12-02T14:21:59.765Z",
  "status": 400,
  "error": "Bad Request",
  "path": "/api/owners"
}
```

### 5. Malformed JSON

```http
POST /api/owners

{"name":
```

Response `400`

```json
{
  "timestamp": "2026-12-02T14:21:59.767Z",
  "status": 400,
  "error": "Bad Request",
  "path": "/api/owners"
}
```
