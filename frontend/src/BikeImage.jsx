import { useEffect, useState } from "react";
import { getJson } from "./api";

export default function BikeImage({ bikeId }) {
  const [img, setImg] = useState(null);
  const [loading, setLoading] = useState(false);

  useEffect(() => {
    if (!bikeId) return;
    let cancelled = false;
    setImg(null);
    setLoading(true);
    getJson(`/bikes/${bikeId}/image`)
      .then((data) => { if (!cancelled) setImg(data); })
      .catch(() => { if (!cancelled) setImg({ imageUrl: null, creditUrl: null }); })
      .finally(() => { if (!cancelled) setLoading(false); });
    return () => { cancelled = true; };
  }, [bikeId]);

  if (loading) {
    return <div className="bike-photo bike-photo-empty">Loading photo…</div>;
  }

  if (!img?.imageUrl) {
    return (
      <div className="bike-photo bike-photo-empty">
        <span className="bike-photo-icon">🏍️</span>
        <span>No photo available yet</span>
      </div>
    );
  }

  return (
    <figure className="bike-photo">
      <img src={img.imageUrl} alt="Bike" loading="lazy" />
      {img.creditUrl && (
        <figcaption>
          <a href={img.creditUrl} target="_blank" rel="noreferrer">Photo credit: Wikimedia Commons</a>
        </figcaption>
      )}
    </figure>
  );
}