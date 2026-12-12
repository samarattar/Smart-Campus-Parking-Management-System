# Smart Campus Parking – Web Application (Spring Boot + REST API)

## Requirements
Java 17+, Maven, MySQL 8, Postman (for the automated API test collection).

## Setup
1. Run `db/smart_campus_parking.sql` in MySQL (creates the database, tables and sample data).
   Running it again resets the database to the sample data.
2. Configure your MySQL username in `application.properties` and set `DB_PASSWORD` (and optionally `JWT_SECRET`)
   as environment variables before running the application.
3. Run: `mvn spring-boot:run`, then open **http://localhost:8080** in the browser (web interface).
   The REST API is available under http://localhost:8080/api.
4. Tests: `mvn test` (unit, integration and input-validation tests).
   The tests also need `DB_PASSWORD` (in IntelliJ: Run → Edit Configurations → Edit configuration templates → JUnit → Environment variables).

## Demo accounts
All sample users use the password **Password123** (fictional data).

| Role | Email |
|---|---|
| Student | reem.ahmed@university.edu.sa |
| Student | sara.qahtani@university.edu.sa |
| Faculty | mona.abdullah@university.edu.sa |
| Faculty | fahad.harbi@university.edu.sa |
| Admin | khaled.alamri@university.edu.sa |

New Student or Faculty accounts can be created from the "Create account" tab.
Admin accounts cannot be self-registered.

## Endpoints
| Feature | Method | Endpoint | Access |
|---|---|---|---|
| F1 | POST | /api/auth/register | Public |
| F1 | POST | /api/auth/login | Public |
| F2 | GET | /api/spots?zone=&status= | Authenticated |
| F3 | GET | /api/zones | Authenticated |
| F4 | GET | /api/spots?type=Faculty | Faculty, Admin |
| F5 | GET | /api/admin/dashboard | Admin |
| F6 | PATCH | /api/spots/{id}/status | Admin |
| F6 | POST | /api/spots | Admin |
| F7 | GET | /api/zones/congestion?zone= | Authenticated |
| F8 | GET | /api/reservations/my | Authenticated |
| F8 | POST | /api/reservations | Authenticated |
| F8 | PATCH | /api/reservations/{id}/cancel | Owner of the reservation or Admin |

Send the token from login as: `Authorization: Bearer <token>`

Errors are returned as JSON: `{"error": "..."}`, and validation errors also include `"fields"`.

## Main rules
- Faculty spots are visible to and can be reserved by Faculty (and Admin) only.
- A reserved spot becomes **Occupied**; cancelling the reservation makes it **Available** again.
- Congestion level: below 50% occupied = LOW, 50–80% = MEDIUM, above 80% = HIGH.

## Quick test in Postman
1. POST /api/auth/login  body: {"email":"reem.ahmed@university.edu.sa","password":"Password123"}
2. Copy the `token` from the response.
3. GET /api/zones  with header Authorization: Bearer <token>
4. PATCH /api/spots/2/status  body: {"status":"Occupied"} with a Student token -> 403 (Admin only)

## Project structure (matches the architecture layers)
Web interface (static/index.html, app.js, app.css) -> security (JWT) -> controller -> service -> repository -> MySQL.
