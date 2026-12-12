import { useEffect, useState } from "react";
import { API, getToken } from "./api";

const fmt = (v, unit = "") =>
  v === null || v === undefined || v === "" ? "n/a" : `${v}${unit}`;

function compareRows(a, b) {
  return [
    ["Mileage", fmt(a.mileageKmpl, " km/l"), fmt(b.mileageKmpl, " km/l")],
    ["CO₂", fmt(a.co2GKm, " g/km"), fmt(b.co2GKm, " g/km")],
    ["Power", fmt(a.powerHp, " hp"), fmt(b.powerHp, " hp")],
    ["Weight", fmt(a.weightKg, " kg"), fmt(b.weightKg, " kg")],
    ["Price", fmt(a.price), fmt(b.price)],
  ];
}

// Save the current pair (dashboard) and list/view/remove saved pairs (profile).
// showList=false shows only the Save button.
export default function SavedComparisons({ aId, bId, showList = true }) {
  const [items, setItems] = useState([]);
  const [message, setMessage] = useState("");
  const [openId, setOpenId] = useState(null);
  const token = getToken();
  const auth = { Authorization: `Bearer ${token}` };

  function load() {
    fetch(`${API}/comparisons`, { headers: auth })
      .then((r) => (r.ok ? r.json() : []))
      .then(setItems)
      .catch(() => setItems([]));
  }

  useEffect(() => {
    if (token) load();
  }, [token]);

  async function save() {
    setMessage("");
    try {
      const res = await fetch(`${API}/comparisons`, {
        method: "POST",
        headers: { ...auth, "Content-Type": "application/json" },
        body: JSON.stringify({ aId, bId }),
      });
      if (!res.ok) {
        const data = await res.json().catch(() => ({}));
        setMessage(data.error || "Couldn't save the comparison.");
        return;
      }
      setMessage("Comparison saved.");
      load();
    } catch {
      setMessage("Couldn't reach the server. Please try again.");
    }
  }

  async function remove(id) {
    try {
      const res = await fetch(`${API}/comparisons/${id}`, { method: "DELETE", headers: auth });
      if (res.ok) {
        setItems((prev) => prev.filter((c) => c.id !== id));
        if (openId === id) setOpenId(null);
      }
    } catch {
      // Ignore network errors; the item stays in the list
    }
  }

  if (!token) return null;

  const current = items.find((c) => c.id === openId);
  const canSave = aId && bId && aId !== bId;

  return (
    <div className="favs">
      {showList && <p className="eyebrow">Saved comparisons</p>}

      {canSave && (
        <button className="cta" onClick={save}>Save this comparison</button>
      )}
      {message && <p className="muted">{message}</p>}

      {showList && (
        <>
          {items.length === 0 && <p className="muted">No saved comparisons yet.</p>}

          <ul className="fav-list">
            {items.map((c) => (
              <li key={c.id}>
                <div>
                  <strong>{c.a.model} vs {c.b.model}</strong>
                  <small>{c.a.brand} · {c.b.brand}</small>
                </div>
                <span>
                  <button className="link" onClick={() => setOpenId(openId === c.id ? null : c.id)}>
                    {openId === c.id ? "Hide" : "View"}
                  </button>{" "}
                  <button className="link" onClick={() => remove(c.id)}>Remove</button>
                </span>
              </li>
            ))}
          </ul>

          {current && (
            <table className="compare" style={{ marginTop: 8, fontSize: 13 }}>
              <thead>
                <tr>
                  <th></th>
                  <th>{current.a.model}</th>
                  <th>{current.b.model}</th>
                </tr>
              </thead>
              <tbody>
                {compareRows(current.a, current.b).map(([label, x, y]) => (
                  <tr key={label}>
                    <td>{label}</td>
                    <td>{x}</td>
                    <td>{y}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          )}
        </>
      )}
    </div>
  );
}