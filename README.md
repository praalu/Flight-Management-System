# Flight Company Management System

Distributed flight management project with:
- Java backend
- C# desktop client (socket-based)
- React web client (REST-based)
- SQLite database (`Flights.DB`)

**Current Project Status:** Final Stage

---

## Final Stage Features

### 1. Java Backend (`FlightBookingServer`)
- REST API for `Flight` CRUD:
  - `GET /flights`
  - `GET /flights/{id}`
  - `POST /flights`
  - `PUT /flights/{id}`
  - `DELETE /flights/{id}`
- Server-Sent Events endpoint for real-time web updates:
  - `GET /flights/stream`
- CORS enabled for React dev server (`http://localhost:5173`).
- Hibernate ORM for `Flight` entity + SQLite persistence.

### 2. C# Desktop Client (`FlighBookingClient`)
- Existing socket-based distributed client remains functional.
- Uses custom TCP communication with backend server for desktop workflow.

### 3. React Web App (`FlightBookingServer/FlightBookingWeb`)
- Student-style single-page frontend using React + Vite.
- Full Flight management:
  - View all flights
  - View flight by id
  - Add flight
  - Update flight
  - Delete flight
- In-app notifications for success/errors.
- Real-time list refresh when another session changes flights (SSE).

---

## How to Run (Final Stage)

### Backend (REST + SSE)
Run `RestApplication.java` (or `.\gradlew.bat bootRun`) from `FlightBookingServer`.
Backend URL:
- `http://localhost:8080`

### React Web App
From `FlightBookingServer/FlightBookingWeb`:
1. `npm install`
2. `npm run dev`

Frontend URL:
- `http://localhost:5173`

### Real-time Check
Open the web app in two tabs. If you add/update/delete a flight in one tab, the other tab updates automatically through SSE.
