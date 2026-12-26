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

export default function Landing({ onStart }) {
  return (
    <div className="landing">
      <div className="landing-inner">
        <span className="landing-logo">
          <BikeIcon size={96} />
        </span>
        <p
          style={{
            maxWidth: 420,
            margin: "0 0 20px",
            padding: "12px 16px",
            borderRadius: 10,
            background: "#fef3c7",
            border: "1px solid #fcd34d",
            color: "#78350f",
            fontSize: 14,
            lineHeight: 1.5,
            textAlign: "center",
          }}
        >
          Sign-in is temporarily unavailable while our database is being reset.
          It should be back in early January. Thanks for your patience.
        </p>
        <button className="landing-btn" onClick={onStart}>Get started</button>
      </div>
    </div>
  );
}