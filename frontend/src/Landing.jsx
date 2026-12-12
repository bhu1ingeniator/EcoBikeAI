export function BikeIcon({ size = 22 }) {
  return (
    <svg width={size} height={size} viewBox="0 0 24 24" fill="none" stroke="currentColor"
      strokeWidth="2" strokeLinecap="round" strokeLinejoin="round" aria-hidden="true">
      <circle cx="5.5" cy="17" r="3.5" />
      <circle cx="18.5" cy="17" r="3.5" />
      <path d="M5.5 17 9 9h6l3.5 8" />
      <path d="M9 9l3 8" />
      <path d="M14 6h2" />
    </svg>
  );
}

// Smoothly scroll to a section on this page instead of jumping
function scrollToId(id) {
  return (e) => {
    e.preventDefault();
    const el = document.getElementById(id);
    if (el) el.scrollIntoView({ behavior: "smooth", block: "start" });
    window.history.replaceState(null, "", `#${id}`);
  };
}

export default function Landing({ onStart }) {
  return (
    <div className="lp">
      <nav className="lp-nav">
        <div className="lp-brand">
          <span className="lp-logo"><BikeIcon /></span>
          EcoBike <span>AI</span>
        </div>
        <div className="lp-links">
          <a href="#features" onClick={scrollToId("features")}>Features</a>
          <a href="#about" onClick={scrollToId("about")}>About</a>
          <a href="#technology" onClick={scrollToId("technology")}>Technology</a>
        </div>
        <div className="lp-nav-right">
          <button className="lp-signin" onClick={onStart}>Sign In</button>
          <button className="cta" onClick={onStart}>Get Started</button>
        </div>
      </nav>

      <section className="lp-hero">
        <div>
          <div className="lp-pill">AI-powered bike intelligence</div>
          <h1>Ride Smarter.<br /><span>Choose Greener.</span></h1>
          <p>
            Explore bike specifications, compare mileage and CO₂ emissions,
            and get AI-driven suggestions for the Indian and global markets.
          </p>
          <div className="lp-actions">
            <button className="cta lg" onClick={onStart}>Explore Dashboard →</button>
            <a className="ghost lg" href="#features" onClick={scrollToId("features")}>Discover Features</a>
          </div>
          <div className="lp-badges">
            <span>India & Global Data</span>
            <span>Data-driven Insights</span>
          </div>
        </div>

        <div className="lp-hero-card">
          <div className="lp-hc-head">
            <div>
              <small>Environmental Overview</small>
              <h4>Bike Intelligence</h4>
            </div>
            <span className="lp-hc-icon"><BikeIcon /></span>
          </div>
          <div className="lp-hc-grid">
            <button className="lp-mini" onClick={scrollToId("compare")}>
              <span>Mileage Analytics</span>
              <strong>Compare</strong>
              <small>Across bike models</small>
            </button>
            <button className="lp-mini" onClick={scrollToId("discover")}>
              <span>AI Suggestions</span>
              <strong>Discover</strong>
              <small>Smarter bike choices</small>
            </button>
          </div>
          <div className="lp-hc-strip">
            <strong>Explore sustainable mobility</strong>
            <small>Compare specifications and environmental estimates.</small>
          </div>
        </div>
      </section>

      <section id="explore" className="lp-features">
        <p className="eyebrow">Compare and Discover</p>
        <h2>Two ways to explore bikes.</h2>
        <p className="lp-sub">Start with any bike, then compare it with another or explore its whole brand.</p>
        <div className="lp-grid">
          <div id="compare" className="lp-card">
            <span className="lp-num">COMPARE</span>
            <h3>Compare two bikes side by side</h3>
            <ul className="lp-list">
              <li>Pick a bike, then click "+ Compare with another bike".</li>
              <li>See mileage, CO₂ emission, engine, power, weight, fuel tank, fuel type, category and price in one table.</li>
              <li>Save a comparison and reopen it later from your profile.</li>
            </ul>
            <button className="cta" onClick={onStart}>Open Compare</button>
          </div>
          <div id="discover" className="lp-card">
            <span className="lp-num">DISCOVER</span>
            <h3>Explore a brand and its bikes</h3>
            <ul className="lp-list">
              <li>Choose a brand to see a CO₂ chart of its models, lowest first.</li>
              <li>Switch between the India and Global datasets.</li>
              <li>Get an AI analysis of any bike and ask questions in the chat.</li>
              <li>Save favourites and see your recently viewed bikes on your profile.</li>
            </ul>
            <button className="cta" onClick={onStart}>Open Discover</button>
          </div>
        </div>
      </section>

      <section id="features" className="lp-features">
        <p className="eyebrow">What EcoBike AI offers</p>
        <h2>Understand your bike beyond performance.</h2>
        <p className="lp-sub">
          One platform to explore bike specifications, efficiency and environmental performance.
        </p>
        <div className="lp-grid">
          <Feature num="01" title="Bike Explorer"
            text="Explore bike brands, models, variants and technical specifications." />
          <Feature num="02" title="Performance Analytics" highlight
            text="Compare mileage, specifications and estimated environmental impact." />
          <Feature num="03" title="AI Intelligence"
            text="Get contextual suggestions and ask questions about any bike in the dataset." />
        </div>
      </section>

      <section id="technology" className="lp-features">
        <p className="eyebrow">Technology</p>
        <h2>Built with modern, production-ready tools.</h2>
        <p className="lp-sub">
          A Java backend, a React frontend, a real database and AI, all connected end to end.
        </p>
        <div className="lp-grid">
          <Feature num="01" title="Backend"
            text="Java 21, Spring Boot, Spring Security with JWT and Google sign-in, JPA and JDBC." />
          <Feature num="02" title="Data"
            text="PostgreSQL with over 26,000 bike records across the Indian and global markets." />
          <Feature num="03" title="Frontend"
            text="React, Vite and Recharts for interactive charts and comparisons." />
          <Feature num="04" title="AI and Hosting"
            text="Google Gemini for bike analysis and chat, hosted on Render and Vercel." />
        </div>
      </section>

      <section id="about" className="lp-cta-band">
        <h2>Make informed choices. Move towards a greener future.</h2>
        <p>EcoBike AI brings bike data and AI-powered analysis together in one place.</p>
        <button className="cta lg" onClick={onStart}>Start Exploring</button>
      </section>

      <footer className="lp-footer">
        <p>© 2026 EcoBike AI. Built for smarter, more sustainable mobility.</p>
      </footer>
    </div>
  );
}

function Feature({ num, title, text, highlight }) {
  return (
    <div className={`lp-card${highlight ? " hl" : ""}`}>
      <span className="lp-num">{num}</span>
      <h3>{title}</h3>
      <p>{text}</p>
    </div>
  );
}