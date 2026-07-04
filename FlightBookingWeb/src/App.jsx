import { useEffect, useMemo, useState } from "react";

const API_BASE = "http://localhost:8081/flights";

function emptyFlight() {
  return {
    destination: "",
    departureTime: "",
    airport: "",
    availableSeats: ""
  };
}

export default function App() {
  const [flights, setFlights] = useState([]);
  const [findId, setFindId] = useState("");
  const [foundFlight, setFoundFlight] = useState(null);
  const [addForm, setAddForm] = useState(emptyFlight());
  const [updateForm, setUpdateForm] = useState({ id: "", ...emptyFlight() });
  const [deleteId, setDeleteId] = useState("");
  const [error, setError] = useState("");
  const [notifications, setNotifications] = useState([]);

  const notify = (text, type = "info") => {
    const id = Date.now() + Math.random();
    setNotifications((prev) => [{ id, text, type }, ...prev].slice(0, 5));
    setTimeout(() => {
      setNotifications((prev) => prev.filter((n) => n.id !== id));
    }, 3500);
  };

  const loadFlights = async () => {
    try {
      setError("");
      const response = await fetch(API_BASE);
      if (!response.ok) throw new Error("Could not load flights.");
      const data = await response.json();
      setFlights(data);
    } catch (e) {
      setError("Backend unavailable or request failed.");
    }
  };

  useEffect(() => {
    loadFlights();
  }, []);

  useEffect(() => {
    const eventSource = new EventSource(`${API_BASE}/stream`);
    eventSource.addEventListener("flight-changed", async () => {
      await loadFlights();
      notify("Another session changed flights.", "info");
    });
    eventSource.onerror = () => {
      setError("Live updates disconnected.");
    };

    return () => {
      eventSource.close();
    };
  }, []);

  const validateFlight = (flight) => {
    if (!flight.destination.trim()) return "Destination is required.";
    if (!flight.airport.trim()) return "Airport is required.";
    if (!flight.departureTime) return "Departure time is required.";
    if (Number(flight.availableSeats) < 0) return "Seats cannot be negative.";
    return "";
  };

  const mapPayload = (flight) => ({
    destination: flight.destination.trim(),
    departureTime: flight.departureTime,
    airport: flight.airport.trim(),
    availableSeats: Number(flight.availableSeats)
  });

  const handleFindById = async () => {
    if (!findId) return;
    try {
      setError("");
      setFoundFlight(null);
      const response = await fetch(`${API_BASE}/${findId}`);
      if (response.status === 404) {
        notify("Flight not found.", "warn");
        return;
      }
      if (!response.ok) throw new Error();
      setFoundFlight(await response.json());
    } catch {
      setError("Could not fetch flight by id.");
    }
  };

  const handleAdd = async (e) => {
    e.preventDefault();
    const validationError = validateFlight(addForm);
    if (validationError) {
      notify(validationError, "warn");
      return;
    }

    try {
      setError("");
      const response = await fetch(API_BASE, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(mapPayload(addForm))
      });
      if (!response.ok) throw new Error();
      setAddForm(emptyFlight());
      await loadFlights();
      notify("Flight added.", "success");
    } catch {
      setError("Could not add flight.");
    }
  };

  const handleUpdate = async (e) => {
    e.preventDefault();
    if (!updateForm.id) {
      notify("Flight id is required for update.", "warn");
      return;
    }
    const validationError = validateFlight(updateForm);
    if (validationError) {
      notify(validationError, "warn");
      return;
    }

    try {
      setError("");
      const response = await fetch(`${API_BASE}/${updateForm.id}`, {
        method: "PUT",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(mapPayload(updateForm))
      });
      if (response.status === 404) {
        notify("Flight for update not found.", "warn");
        return;
      }
      if (!response.ok) throw new Error();
      await loadFlights();
      notify("Flight updated.", "success");
    } catch {
      setError("Could not update flight.");
    }
  };

  const handleDelete = async (e) => {
    e.preventDefault();
    if (!deleteId) {
      notify("Flight id is required for delete.", "warn");
      return;
    }

    try {
      setError("");
      const response = await fetch(`${API_BASE}/${deleteId}`, { method: "DELETE" });
      if (response.status === 404) {
        notify("Flight for delete not found.", "warn");
        return;
      }
      if (!response.ok) throw new Error();
      setDeleteId("");
      await loadFlights();
      notify("Flight deleted.", "success");
    } catch {
      setError("Could not delete flight.");
    }
  };

  const sortedFlights = useMemo(
    () => [...flights].sort((a, b) => Number(a.id) - Number(b.id)),
    [flights]
  );

  return (
    <div className="page">
      <h1>Flight Manager</h1>
      {error && <p className="error">{error}</p>}

      <div className="notifications">
        {notifications.map((n) => (
          <div className={`note ${n.type}`} key={n.id}>
            {n.text}
          </div>
        ))}
      </div>

      <section className="panel">
        <h2>All Flights</h2>
        <button onClick={loadFlights}>Refresh</button>
        <table>
          <thead>
            <tr>
              <th>Id</th>
              <th>Destination</th>
              <th>Departure Time</th>
              <th>Airport</th>
              <th>Seats</th>
            </tr>
          </thead>
          <tbody>
            {sortedFlights.map((f) => (
              <tr key={f.id}>
                <td>{f.id}</td>
                <td>{f.destination}</td>
                <td>{f.departureTime}</td>
                <td>{f.airport}</td>
                <td>{f.availableSeats}</td>
              </tr>
            ))}
          </tbody>
        </table>
      </section>

      <section className="panel">
        <h2>Find Flight By Id</h2>
        <div className="row">
          <input
            type="number"
            placeholder="Flight id"
            value={findId}
            onChange={(e) => setFindId(e.target.value)}
          />
          <button onClick={handleFindById}>Find</button>
        </div>
        {foundFlight && (
          <div className="result">
            #{foundFlight.id} | {foundFlight.destination} | {foundFlight.departureTime} |{" "}
            {foundFlight.airport} | seats: {foundFlight.availableSeats}
          </div>
        )}
      </section>

      <section className="panel">
        <h2>Add Flight</h2>
        <form onSubmit={handleAdd} className="form">
          <input
            placeholder="Destination"
            value={addForm.destination}
            onChange={(e) => setAddForm({ ...addForm, destination: e.target.value })}
          />
          <input
            type="datetime-local"
            value={addForm.departureTime}
            onChange={(e) => setAddForm({ ...addForm, departureTime: e.target.value })}
          />
          <input
            placeholder="Airport"
            value={addForm.airport}
            onChange={(e) => setAddForm({ ...addForm, airport: e.target.value })}
          />
          <input
            type="number"
            placeholder="Available seats"
            value={addForm.availableSeats}
            onChange={(e) => setAddForm({ ...addForm, availableSeats: e.target.value })}
          />
          <button type="submit">Add</button>
        </form>
      </section>

      <section className="panel">
        <h2>Update Flight</h2>
        <form onSubmit={handleUpdate} className="form">
          <input
            type="number"
            placeholder="Id"
            value={updateForm.id}
            onChange={(e) => setUpdateForm({ ...updateForm, id: e.target.value })}
          />
          <input
            placeholder="Destination"
            value={updateForm.destination}
            onChange={(e) => setUpdateForm({ ...updateForm, destination: e.target.value })}
          />
          <input
            type="datetime-local"
            value={updateForm.departureTime}
            onChange={(e) => setUpdateForm({ ...updateForm, departureTime: e.target.value })}
          />
          <input
            placeholder="Airport"
            value={updateForm.airport}
            onChange={(e) => setUpdateForm({ ...updateForm, airport: e.target.value })}
          />
          <input
            type="number"
            placeholder="Available seats"
            value={updateForm.availableSeats}
            onChange={(e) => setUpdateForm({ ...updateForm, availableSeats: e.target.value })}
          />
          <button type="submit">Update</button>
        </form>
      </section>

      <section className="panel">
        <h2>Delete Flight</h2>
        <form onSubmit={handleDelete} className="row">
          <input
            type="number"
            placeholder="Id"
            value={deleteId}
            onChange={(e) => setDeleteId(e.target.value)}
          />
          <button type="submit">Delete</button>
        </form>
      </section>
    </div>
  );
}
