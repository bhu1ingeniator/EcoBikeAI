// Shows a Google profile picture if there is one, otherwise the first letter of the name
export default function Avatar({ src, name, size = 36 }) {
  if (src) {
    return (
      <img
        src={src}
        alt={name || "Profile"}
        referrerPolicy="no-referrer"
        width={size}
        height={size}
        style={{ borderRadius: "50%", objectFit: "cover", display: "block", flexShrink: 0 }}
      />
    );
  }
  const initial = (name || "?").charAt(0).toUpperCase();
  return (
    <span
      style={{
        width: size,
        height: size,
        borderRadius: "50%",
        background: "var(--accent)",
        color: "#fff",
        display: "inline-grid",
        placeItems: "center",
        fontWeight: 700,
        fontSize: Math.round(size * 0.45),
        flexShrink: 0,
      }}
    >
      {initial}
    </span>
  );
}