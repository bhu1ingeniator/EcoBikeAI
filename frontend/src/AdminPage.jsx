import { useEffect, useState } from "react";
import { getJson } from "./api";
import Avatar from "./Avatar";
import "./App.css";

const fmtDate = (iso) =>
  iso
    ? new Date(iso).toLocaleString("en-IN", {
        timeZone: "Asia/Kolkata",
        dateStyle: "medium",
        timeStyle: "short",
      })
    : "Not yet";

export default function AdminPage({ onBack }) {
  const [data, setData] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  function load() {
    setLoading(true);
    setError("");
    getJson("/admin/users")
      .then((d) => setData(d))
      .catch((e) => {
        setError(
          e.status === 403
            ? "This page is for the admin only."
            : "Couldn't load users. Please try again."
        );
      })
      .finally(() => setLoading(false));
  }

  useEffect(() => {
    load();
  }, []);

  return (
    <div className="app">
      <header>
        <div className="logo">
          <span className="logo-text">Admin<span>Panel</span></span>
        </div>
        <div className="header-right">
          <button className="link" onClick={onBack}>Back to dashboard</button>
        </div>
      </header>

      <main style={{ maxWidth: 1100, margin: "0 auto", padding: 24 }}>
        <div className="chart-card">
          <p className="eyebrow">Users</p>

          {loading && (
            <p className="muted"><span className="spinner" />Loading...</p>
          )}
          {error && <p className="muted">{error}</p>}

          {data && (
            <>
              <p className="muted">
                Total users: {data.total}. Most recent sign-in first.
              </p>
              <div className="table-wrap">
                <table className="compare">
                  <thead>
                    <tr>
                      <th>Name</th>
                      <th>Email</th>
                      <th>Joined</th>
                      <th>Last signed in</th>
                    </tr>
                  </thead>
                  <tbody>
                    {data.users.map((u) => (
                      <tr key={u.id}>
                        <td>
                          <div style={{ display: "flex", alignItems: "center", gap: 10 }}>
                            <Avatar src={u.pictureUrl} name={u.name} size={32} />
                            <span>{u.name}</span>
                          </div>
                        </td>
                        <td>{u.email}</td>
                        <td>{fmtDate(u.createdAt)}</td>
                        <td>{fmtDate(u.lastLoginAt)}</td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            </>
          )}

          <button className="ghost" onClick={load} disabled={loading}>
            Refresh
          </button>
        </div>
      </main>
    </div>
  );
}