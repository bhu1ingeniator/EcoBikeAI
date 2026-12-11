import { useEffect, useState } from "react";
import { API, getToken } from "./api";

// Lists the signed-in user's saved bikes. Reloads when refreshKey changes.
export default function FavoritesList({ refreshKey }) {
  const [items, setItems] = useState([]);
  const [loading, setLoading] = useState(false);
  const token = getToken();

  useEffect(() => {
    if (!token) return;
    let cancelled = false;
    setLoading(true);
    fetch(`${API}/favorites`, { headers: { Authorization: `Bearer ${token}` } })
      .then((r) => (r.ok ? r.json() : []))
      .then((data) => { if (!cancelled) setItems(data); })
      .catch(() => { if (!cancelled) setItems([]); })
      .finally(() => { if (!cancelled) setLoading(false); });
    return () => { cancelled = true; };
  }, [token, refreshKey]);

  async function remove(bikeId) {
    try {
      const res = await fetch(`${API}/favorites/${bikeId}`, {
        method: "DELETE",
        headers: { Authorization: `Bearer ${token}` },
      });
      if (res.ok) setItems((prev) => prev.filter((b) => b.id !== bikeId));
    } catch {
      // Ignore network errors; the item stays in the list
    }
  }

  if (!token) return null;

  return (
    <div className="favs">
      <p className="eyebrow">My favourites</p>
      {loading && <p className="muted">Loading...</p>}
      {!loading && items.length === 0 && (
        <p className="muted">No favourites yet. Click "Save" next to a bike to add it here.</p>
      )}
      <ul className="fav-list">
        {items.map((b) => (
          <li key={b.id}>
            <div>
              <strong>{b.brand} {b.model}</strong>
              <small>{b.year ?? ""} · {b.mileageKmpl ? `${b.mileageKmpl} km/l` : "mileage n/a"}</small>
            </div>
            <button className="link" onClick={() => remove(b.id)}>Remove</button>
          </li>
        ))}
      </ul>
    </div>
  );
}