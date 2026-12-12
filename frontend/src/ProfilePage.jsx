import { useEffect, useState } from "react";
import { API, getToken } from "./api";
import FavoritesList from "./FavoritesList";
import SavedComparisons from "./SavedComparisons";

function Stat({ label, value }) {
  return (
    <div className="stat-tile">
      <strong>{value}</strong>
      <span>{label}</span>
    </div>
  );
}

export default function ProfilePage({ onBack, onSignOut }) {
  const [profile, setProfile] = useState(null);
  const [recent, setRecent] = useState([]);
  const [error, setError] = useState("");
  const token = getToken();

  useEffect(() => {
    if (!token) return;
    const headers = { Authorization: `Bearer ${token}` };

    fetch(`${API}/profile`, { headers })
      .then((r) => (r.ok ? r.json() : Promise.reject()))
      .then(setProfile)
      .catch(() => setError("Couldn't load your profile. Please try again."));

    fetch(`${API}/history`, { headers })
      .then((r) => (r.ok ? r.json() : []))
      .then(setRecent)
      .catch(() => {});
  }, [token]);

  const initial = profile?.name?.charAt(0).toUpperCase() || "?";

  return (
    <div className="profile-page">
      <div className="profile-top">
        <button className="ghost" onClick={onBack}>← Back to dashboard</button>
        <button className="ghost" onClick={onSignOut}>Sign out</button>
      </div>

      <h1 className="profile-title">Your profile</h1>

      {error && <p className="auth-error">{error}</p>}

      {profile && (
        <>
          <section className="profile-card profile-header">
            <div className="profile-avatar">{initial}</div>
            <div>
              <div className="profile-name">{profile.name}</div>
              <div className="profile-email">{profile.email}</div>
              <div className="profile-meta">
                <span>Signed in with: {profile.signInMethods.join(", ") || "n/a"}</span>
                {profile.memberSince && (
                  <span>Member since: {new Date(profile.memberSince).toLocaleDateString()}</span>
                )}
              </div>
            </div>
          </section>

          <div className="stat-row">
            <Stat label="Favourites" value={profile.favouritesCount} />
            <Stat label="Saved comparisons" value={profile.comparisonsCount} />
            <Stat label="Bikes viewed" value={profile.viewedCount} />
          </div>
        </>
      )}

      <section className="profile-card">
        <p className="eyebrow">Recently viewed</p>
        {recent.length === 0 && <p className="muted">Bikes you open will appear here.</p>}
        <ul className="fav-list">
          {recent.map((b) => (
            <li key={b.id}>
              <div>
                <strong>{b.brand} {b.model}</strong>
                <small>{b.year ?? ""} · {b.mileageKmpl ? `${b.mileageKmpl} km/l` : "mileage n/a"}</small>
              </div>
            </li>
          ))}
        </ul>
      </section>

      <section className="profile-card">
        <FavoritesList />
      </section>

      <section className="profile-card">
        <SavedComparisons aId={null} bId={null} />
      </section>
    </div>
  );
}