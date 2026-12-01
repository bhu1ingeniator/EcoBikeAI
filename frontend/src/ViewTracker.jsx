import { useEffect } from "react";
import { API, getToken } from "./api";

// Records that the signed-in user viewed this bike. Renders nothing.
export default function ViewTracker({ bikeId }) {
  useEffect(() => {
    const token = getToken();
    if (!token || !bikeId) return;
    fetch(`${API}/history/${bikeId}`, {
      method: "POST",
      headers: { Authorization: `Bearer ${token}` },
    }).catch(() => {});
  }, [bikeId]);

  return null;
}