import { useEffect, useState } from "react";
import { API, getToken } from "./api";

// A star button for one bike. Hidden when the user is signed out.
export default function FavoriteButton({ bikeId }) {
  const [saved, setSaved] = useState(false);
  const [busy, setBusy] = useState(false);
  const token = getToken();

  useEffect(() => {
    if (!token || !bikeId) return;
    let cancelled = false;
    fetch(`${API}/favorites/ids`, { headers: { Authorization: `Bearer ${token}` } })
      .then((r) => (r.ok ? r.json() : []))
      .then((ids) => {
        if (!cancelled) setSaved(ids.includes(bikeId));
      })
      .catch(() => {});
    return () => {
      cancelled = true;
    };
  }, [bikeId, token]);

  if (!token) return null;

  async function toggle() {
    setBusy(true);
    try {
      const res = await fetch(`${API}/favorites/${bikeId}`, {
        method: saved ? "DELETE" : "POST",
        headers: { Authorization: `Bearer ${token}` },
      });
      if (res.ok) setSaved(!saved);
    } catch {
      // Ignore network errors; the star stays as it was
    } finally {
      setBusy(false);
    }
  }

  return (
    <button
      className={`fav-btn${saved ? " on" : ""}`}  
      onClick={toggle}
      disabled={busy}
      aria-pressed={saved}
      title={saved ? "Remove from favourites" : "Add to favourites"}
    >
      {saved ? "★ Saved" : "☆ Save"}
    </button>
  );
}