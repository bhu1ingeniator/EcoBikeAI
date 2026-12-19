import { useEffect, useState } from "react";
import { getJson, postJson, getToken, setToken } from "./api";
import {
  BarChart, Bar, XAxis, YAxis, Tooltip, CartesianGrid, ResponsiveContainer,
} from "recharts";
import Landing, { BikeIcon } from "./Landing";
import Auth from "./Auth";
import FavoriteButton from "./FavoriteButton";
import SavedComparisons from "./SavedComparisons";
import ChatPanel from "./ChatPanel";
import ViewTracker from "./ViewTracker";
import ProfilePage from "./ProfilePage";
import BikeImage from "./BikeImage";
import AdminPage from "./AdminPage";
import Avatar from "./Avatar";
import "./App.css";

const FRIENDLY_ERROR =
  "Couldn't load data. The server may be waking up (free hosting), so please try again in a minute.";

const SOURCE_LABELS = {
  DATASET: "Dataset",
  ESTIMATED: "Estimated",
  ZERO_TAILPIPE: "Electric (zero tailpipe)",
};

const fmt = (v, unit = "") =>
  v === null || v === undefined || v === "" ? "Not in dataset" : `${v}${unit}`;

const sourceLabel = (s) => SOURCE_LABELS[s] || s || "";

const priceOf = (b) => {
  if (!b.price) return "Not in dataset";
  const symbol = b.currency === "INR" ? "₹" : "$";
  return `${symbol} ${b.price.toLocaleString()}`;
};

// One bike picker: brand -> model -> variant
function useBikePicker(region, setError, withStats) {
  const [brand, setBrand] = useState("");
  const [models, setModels] = useState([]);
  const [modelText, setModelText] = useState("");
  const [model, setModel] = useState("");
  const [variants, setVariants] = useState([]);
  const [selected, setSelected] = useState(null);
  const [stats, setStats] = useState(null);
  const [loadingModels, setLoadingModels] = useState(false);
  const [loadingBike, setLoadingBike] = useState(false);

  useEffect(() => {
    setModelText("");
    setModel("");
    setVariants([]);
    setSelected(null);
    setStats(null);
    setModels([]);
    if (!brand) return;

    let cancelled = false;
    setLoadingModels(true);
    getJson(`/bikes/models?region=${region}&brand=${encodeURIComponent(brand)}`)
      .then((m) => { if (!cancelled) setModels(m); })
      .catch(() => { if (!cancelled) setError(FRIENDLY_ERROR); })
      .finally(() => { if (!cancelled) setLoadingModels(false); });

    if (withStats) {
      getJson(`/stats/brand?region=${region}&brand=${encodeURIComponent(brand)}`)
        .then((s) => { if (!cancelled) setStats(s); })
        .catch(() => {});
    }
    return () => { cancelled = true; };
  }, [brand, region]); // eslint-disable-line react-hooks/exhaustive-deps

  useEffect(() => {
    setSelected(null);
    setVariants([]);
    if (!model) return;

    let cancelled = false;
    setLoadingBike(true);
    getJson(`/bikes?region=${region}&brand=${encodeURIComponent(brand)}&model=${encodeURIComponent(model)}`)
      .then((v) => {
        if (!cancelled) {
          setVariants(v);
          setSelected(v[0] ?? null);
        }
      })
      .catch(() => { if (!cancelled) setError(FRIENDLY_ERROR); })
      .finally(() => { if (!cancelled) setLoadingBike(false); });
    return () => { cancelled = true; };
  }, [model]); // eslint-disable-line react-hooks/exhaustive-deps

  function onModelInput(value) {
    setModelText(value);
    setModel(models.includes(value) ? value : "");
  }

  function onVariantChange(id) {
    setSelected(variants.find((v) => String(v.id) === id) ?? null);
  }

  return {
    brand, setBrand, models, modelText, onModelInput, loadingModels,
    variants, selected, setSelected, onVariantChange, loadingBike, stats,
  };
}

export default function App() {
  const [screen, setScreen] = useState("landing");
  const [user, setUser] = useState(null);
  // True while we check a saved login token on page load
  const [checking, setChecking] = useState(() => !!getToken());
  const [region, setRegion] = useState("INDIA");
  const [brands, setBrands] = useState([]);
  const [loadingBrands, setLoadingBrands] = useState(false);
  const [error, setError] = useState("");
  const [analysis, setAnalysis] = useState("");
  const [aiLoading, setAiLoading] = useState(false);
  const [compareOn, setCompareOn] = useState(false);
  const [chatOpen, setChatOpen] = useState(false);
  const [enrich, setEnrich] = useState(null);
  const [enriching, setEnriching] = useState(false);
  const [enrichError, setEnrichError] = useState("");
  const [otherEnrich, setOtherEnrich] = useState(null);
  const [otherEnriching, setOtherEnriching] = useState(false);
  const [otherEnrichError, setOtherEnrichError] = useState("");

  const main = useBikePicker(region, setError, true);
  const other = useBikePicker(region, setError, false);

  // On page load, if a saved login token is still valid, sign the user back in
  // and go straight to the dashboard
  useEffect(() => {
    if (!getToken()) return;
    getJson("/auth/me")
      .then((u) => {
        setUser(u);
        setScreen("app");
      })
      .catch(() => setToken(null))
      .finally(() => setChecking(false));
  }, []);

  useEffect(() => {
    setAnalysis("");
    main.setBrand("");
    other.setBrand("");

    let cancelled = false;
    setLoadingBrands(true);
    getJson(`/bikes/brands?region=${region}`)
      .then((b) => {
        if (!cancelled) {
          setBrands(b);
          setError("");
        }
      })
      .catch(() => { if (!cancelled) setError(FRIENDLY_ERROR); })
      .finally(() => { if (!cancelled) setLoadingBrands(false); });
    return () => { cancelled = true; };
  }, [region]); // eslint-disable-line react-hooks/exhaustive-deps

  useEffect(() => {
    setAnalysis("");
    setChatOpen(false);
  }, [main.selected?.id]);

  // Look up missing specs from the web for the selected bike (signed-in users only)
  useEffect(() => {
    setEnrich(null);
    setEnrichError("");
    if (!user || !main.selected) {
      setEnriching(false);
      return;
    }
    let cancelled = false;
    setEnriching(true);
    postJson(`/ai/bikes/${main.selected.id}/enrich`, {})
      .then((d) => {
        if (cancelled) return;
        setEnrich(d);
        // Reload the bike so the side-by-side table gets the saved values too
        getJson(`/bikes/${main.selected.id}`)
          .then((b) => { if (!cancelled) main.setSelected(b); })
          .catch(() => {});
      })
      .catch((e) => { if (!cancelled) setEnrichError(e.message || "Lookup failed"); })
      .finally(() => { if (!cancelled) setEnriching(false); });
    return () => { cancelled = true; };
  }, [main.selected?.id, user]); // eslint-disable-line react-hooks/exhaustive-deps

  // Look up missing specs for the bike in the compare slot too (signed-in users only)
  useEffect(() => {
    setOtherEnrich(null);
    setOtherEnrichError("");
    if (!user || !other.selected) {
      setOtherEnriching(false);
      return;
    }
    let cancelled = false;
    setOtherEnriching(true);
    postJson(`/ai/bikes/${other.selected.id}/enrich`, {})
      .then((d) => {
        if (cancelled) return;
        setOtherEnrich(d);
        // Reload the bike so the side-by-side table gets the saved values
        return getJson(`/bikes/${other.selected.id}`)
          .then((b) => { if (!cancelled) other.setSelected(b); });
      })
      .catch((e) => { if (!cancelled) setOtherEnrichError(e.message || "Lookup failed"); })
      .finally(() => { if (!cancelled) setOtherEnriching(false); });
    return () => { cancelled = true; };
  }, [other.selected?.id, user]); // eslint-disable-line react-hooks/exhaustive-deps

  async function analyze() {
    if (!user) {
      setAnalysis("Sign in to get an AI analysis of this bike.");
      return;
    }
    if (!main.selected) return;
    setAiLoading(true);
    setAnalysis("");
    try {
      const data = await postJson("/ai/analyze", { id: main.selected.id });
      setAnalysis(data.analysis);
    } catch (e) {
      if (e.status === 401 || e.status === 403) {
        setToken(null);
        setUser(null);
        setAnalysis("Your session has ended. Please sign in again.");
      } else {
        setAnalysis(`Couldn't get an analysis: ${e.message}`);
      }
    } finally {
      setAiLoading(false);
    }
  }

  function signOut() {
    setToken(null);
    setUser(null);
    setAnalysis("");
    setScreen("landing");
  }

  // Wait for the saved-login check before choosing a screen
  if (checking) {
    return <div className="empty"><span className="spinner" />Loading...</div>;
  }

  // Only signed-in users can enter the dashboard, profile or admin page
  if (screen === "landing") {
    return (
      <Landing
        onStart={() => setScreen(user ? "app" : "login")}
        onSignIn={() => setScreen("login")}
        onRegister={() => setScreen("register")}
      />
    );
  }

  if (!user || (screen !== "app" && screen !== "profile" && screen !== "admin")) {
    return (
      <Auth
        mode={screen === "register" ? "register" : "login"}
        onSwitch={setScreen}
        onBack={() => setScreen("landing")}
        onAuthed={(u) => {
          setUser(u);
          setScreen("app");
          // Ask the server again so we also learn whether this user is the admin and their picture
          getJson("/auth/me")
            .then((me) => setUser(me))
            .catch(() => {});
        }}
      />
    );
  }

  if (screen === "profile") {
    return (
      <ProfilePage
        user={user}
        onBack={() => setScreen("app")}
        onSignOut={signOut}
      />
    );
  }

  if (screen === "admin") {
    return <AdminPage onBack={() => setScreen("app")} />;
  }

  const s = main.selected;
  const o = other.selected;

  // Use the dataset value when present, otherwise the web-sourced value
  const webVal = (dataVal, key) => (dataVal != null ? dataVal : (enrich?.[key] ?? null));
  const webTag = (dataVal, key) => {
    if (dataVal != null && s?.webFields?.includes(key)) return s.webLive === false ? "AI estimate" : "From web";
    if (dataVal == null && enrich?.[key] != null) return enrich.live === false ? "AI estimate" : "From web";
    return undefined;
  };
  const mileage = s ? webVal(s.mileageKmpl, "mileageKmpl") : null;
  // CO₂ for petrol bikes: about 2310 g of CO₂ per litre burned
  const derivedCo2 = s && s.co2GKm == null && mileage && s.fuelType === "Petrol"
    ? Math.round(2310 / mileage)
    : null;
  const webFound = enrich && [
    enrich.powerHp, enrich.weightKg, enrich.fuelTankL, enrich.mileageKmpl, enrich.transmission,
  ].some((v) => v != null);
  const otherFound = otherEnrich && [
    otherEnrich.powerHp, otherEnrich.weightKg, otherEnrich.fuelTankL,
    otherEnrich.mileageKmpl, otherEnrich.transmission,
  ].some((v) => v != null);

  return (
    <div className="app">
      <header>
        <div className="logo">
          <BikeIcon size={24} />
          <span className="logo-text">EcoBike<span>AI</span></span>
        </div>
        <div className="header-right">
          <div className="toggle">
            <button className={region === "INDIA" ? "on" : ""} onClick={() => setRegion("INDIA")}>India</button>
            <button className={region === "GLOBAL" ? "on" : ""} onClick={() => setRegion("GLOBAL")}>Global</button>
          </div>
          {user ? (
            <div className="user-box">
              {user.isAdmin && (
                <button className="link" onClick={() => setScreen("admin")}>Admin</button>
              )}
              <button className="link" onClick={() => setScreen("profile")}>Profile</button>
              <Avatar src={user.picture} name={user.name} size={32} />
              <span className="user-name">{user.name}</span>
              <button className="link" onClick={signOut}>Sign out</button>
            </div>
          ) : (
            <button className="cta" onClick={() => setScreen("login")}>Sign in</button>
          )}
        </div>
      </header>

      {error && (
        <div className="error">
          <span>{error}</span>
          <button className="link" onClick={() => setError("")}>Dismiss</button>
        </div>
      )}

      <div className="layout">
        <aside className="panel">
          <p className="eyebrow">Find your bike</p>
          <PickerFields picker={main} brands={brands} loadingBrands={loadingBrands} idPrefix="main" />

          <button className="link compare-toggle" onClick={() => setCompareOn(!compareOn)}>
            {compareOn ? "Stop comparing" : "+ Compare with another bike"}
          </button>

          {compareOn && (
            <>
              <p className="eyebrow compare-title">Compare with</p>
              <PickerFields picker={other} brands={brands} loadingBrands={loadingBrands} idPrefix="other" />
            </>
          )}
          {compareOn && s && o && (
            <SavedComparisons aId={s.id} bId={o.id} showList={false} />
          )}
        </aside>

        <main className="main">
          {s && <ViewTracker bikeId={s.id} />}

          {s && main.stats && <BrandChart stats={main.stats} region={region} />}

          {main.loadingBike && (
            <div className="empty"><span className="spinner" />Loading bike details...</div>
          )}

          {!s && !main.loadingBike && (
            <div className="empty">Choose a model to see its details.</div>
          )}

          {s && !main.loadingBike && (
            <section>
              <p className="eyebrow">Selected bike</p>
              <BikeImage bikeId={s.id} />
              <div style={{ display: "flex", alignItems: "center", gap: 12, flexWrap: "wrap" }}>
                <h2 className="section-title">{s.brand} {s.model}</h2>
                <FavoriteButton bikeId={s.id} />
              </div>
              <div className="cards">
                <Card label="Mileage" value={fmt(mileage, " km/l")} sub={webTag(s.mileageKmpl, "mileageKmpl")} />
                <Card
                  label="CO₂ emission"
                  value={fmt(s.co2GKm ?? derivedCo2, " g/km")}
                  sub={s.co2GKm != null ? sourceLabel(s.co2Source) : derivedCo2 != null ? "Estimated from mileage" : undefined}
                />
                <Card label="Engine" value={fmt(s.engineCc, " cc")} />
                <Card label="Power" value={fmt(webVal(s.powerHp, "powerHp"), " hp")} sub={webTag(s.powerHp, "powerHp")} />
                <Card label="Weight" value={fmt(webVal(s.weightKg, "weightKg"), " kg")} sub={webTag(s.weightKg, "weightKg")} />
                <Card label="Fuel tank" value={fmt(webVal(s.fuelTankL, "fuelTankL"), " L")} sub={webTag(s.fuelTankL, "fuelTankL")} />
                <Card label="Fuel type" value={fmt(s.fuelType)} />
                <Card label="Transmission" value={fmt(webVal(s.transmission, "transmission"))} sub={webTag(s.transmission, "transmission")} />
                <Card label="Category" value={fmt(s.category)} />
                <Card label="Price" value={priceOf(s)} />
              </div>

              {enriching && (
                <p className="muted"><span className="spinner" />Looking up missing details on the web…</p>
              )}
              {!user && <p className="muted">Sign in to fill in missing details from the web.</p>}
              {enrichError && <p className="muted">Couldn't fill details from the web: {enrichError}</p>}
              {enrich && !enrichError && !webFound && (
                <p className="muted">No specs were found on the web for this bike.</p>
              )}
              {enrich && enrich.sources.length > 0 && (
                <p className="muted">
                  Web sources:{" "}
                  {enrich.sources.slice(0, 4).map((u, i) => (
                    <a key={u} href={u} target="_blank" rel="noreferrer" style={{ marginRight: 8 }}>[{i + 1}]</a>
                  ))}
                </p>
              )}
            </section>
          )}

          {compareOn && o && (
            <div className="compare-status">
              {otherEnriching && (
                <p className="muted"><span className="spinner" />Looking up {o.brand} {o.model} on the web…</p>
              )}
              {!user && <p className="muted">Sign in to fill in missing details for the compare bike.</p>}
              {otherEnrichError && (
                <p className="muted">Couldn't fill details for {o.brand} {o.model}: {otherEnrichError}</p>
              )}
              {otherEnrich && !otherEnrichError && !otherFound && (
                <p className="muted">No specs were found on the web for {o.brand} {o.model}.</p>
              )}
            </div>
          )}

          {compareOn && s && o && <CompareTable a={s} b={o} />}
        </main>

        <aside className="panel ai">
          <p className="eyebrow">AI suggestions</p>
          <button className="cta" onClick={analyze} disabled={!s || aiLoading}>
            {aiLoading ? "Analysing..." : "Analyse this bike"}
          </button>
          <pre className="analysis">{analysis}</pre>

          {s && (
            <button className="ghost" onClick={() => setChatOpen(!chatOpen)}>
              {chatOpen ? "Hide chat" : "Ask about this bike"}
            </button>
          )}
          {s && chatOpen && <ChatPanel key={s.id} bikeId={s.id} />}
        </aside>
      </div>
    </div>
  );
}

function PickerFields({ picker, brands, loadingBrands, idPrefix }) {
  return (
    <>
      <label>Brand</label>
      <select
        value={picker.brand}
        disabled={loadingBrands}
        onChange={(e) => picker.setBrand(e.target.value)}
      >
        <option value="">{loadingBrands ? "Loading brands..." : "Select brand"}</option>
        {brands.map((b) => <option key={b} value={b}>{b}</option>)}
      </select>

      <label>Model</label>
      <input
        list={`${idPrefix}-models`}
        className="search"
        disabled={!picker.brand || picker.loadingModels}
        placeholder={
          !picker.brand ? "Choose a brand first"
            : picker.loadingModels ? "Loading models..."
            : "Type to search a model"
        }
        value={picker.modelText}
        onChange={(e) => picker.onModelInput(e.target.value)}
      />
      <datalist id={`${idPrefix}-models`}>
        {picker.models.map((m) => <option key={m} value={m} />)}
      </datalist>

      {picker.variants.length > 1 && (
        <>
          <label>Variant</label>
          <select
            value={picker.selected?.id ?? ""}
            onChange={(e) => picker.onVariantChange(e.target.value)}
          >
            {picker.variants.map((v) => (
              <option key={v.id} value={v.id}>
                {v.year ?? "Variant"} {v.price ? `(${v.price})` : ""}
              </option>
            ))}
          </select>
        </>
      )}
    </>
  );
}

function BrandChart({ stats, region }) {
  if (!stats) return null;
  const data = stats.models.map((m) => ({ name: m.model, co2: Number(m.co2) }));
  if (data.length === 0) {
    return (
      <div className="empty">
        No tailpipe CO₂ data for this brand. It may be electric-only.
      </div>
    );
  }
  return (
    <div className="chart-card">
      <p className="eyebrow">Brand CO₂ overview</p>
      <h3>{stats.brand}: CO₂ by model (g/km, lowest first)</h3>
      <p className="muted">
        Brand average: {stats.summary.avg_co2 ?? "n/a"} g/km across {stats.summary.models} models.
        {region === "INDIA" && " India CO₂ values are estimated from mileage."}
      </p>
      <ResponsiveContainer width="100%" height={340}>
        <BarChart data={data}>
          <CartesianGrid strokeDasharray="3 3" stroke="#e5e7eb" />
          <XAxis
            dataKey="name"
            stroke="#6b7280"
            angle={-35}
            textAnchor="end"
            height={90}
            interval={0}
            tick={{ fontSize: 11 }}
          />
          <YAxis stroke="#6b7280" />
          <Tooltip contentStyle={{ background: "#ffffff", border: "1px solid #e5e7eb" }} />
          <Bar dataKey="co2" fill="#16a34a" name="CO₂ (g/km)" />
        </BarChart>
      </ResponsiveContainer>
    </div>
  );
}

function CompareTable({ a, b }) {
  const rows = [
    ["Mileage", fmt(a.mileageKmpl, " km/l"), fmt(b.mileageKmpl, " km/l")],
    ["CO₂ emission", fmt(a.co2GKm, " g/km"), fmt(b.co2GKm, " g/km")],
    ["Engine", fmt(a.engineCc, " cc"), fmt(b.engineCc, " cc")],
    ["Power", fmt(a.powerHp, " hp"), fmt(b.powerHp, " hp")],
    ["Weight", fmt(a.weightKg, " kg"), fmt(b.weightKg, " kg")],
    ["Fuel tank", fmt(a.fuelTankL, " L"), fmt(b.fuelTankL, " L")],
    ["Fuel type", fmt(a.fuelType), fmt(b.fuelType)],
    ["Category", fmt(a.category), fmt(b.category)],
    ["Price", priceOf(a), priceOf(b)],
  ];
  return (
    <div className="chart-card">
      <p className="eyebrow">Side by side</p>
      <p className="muted">Values from web lookups or AI estimates are included.</p>
      <div className="table-wrap">
        <table className="compare">
          <thead>
            <tr>
              <th></th>
              <th>{a.brand} {a.model}</th>
              <th>{b.brand} {b.model}</th>
            </tr>
          </thead>
          <tbody>
            {rows.map(([label, x, y]) => (
              <tr key={label}>
                <td>{label}</td>
                <td>{x}</td>
                <td>{y}</td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  );
}

// overflowWrap lets long words such as "Premium/Cruiser" wrap inside the box
function Card({ label, value, sub }) {
  return (
    <div className="card">
      <span>{label}</span>
      <strong style={{ overflowWrap: "anywhere" }}>{value}</strong>
      {sub && <small>{sub}</small>}
    </div>
  );
}