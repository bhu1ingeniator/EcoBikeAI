import { useEffect, useRef, useState } from "react";
import { API, getToken } from "./api";

// Chat about one bike. Keep a fresh panel per bike (use key={bikeId} where it's rendered).
export default function ChatPanel({ bikeId }) {
  const [messages, setMessages] = useState([]); // { role: "user" | "model", text }
  const [input, setInput] = useState("");
  const [busy, setBusy] = useState(false);
  const bottomRef = useRef(null);

  useEffect(() => {
    bottomRef.current?.scrollIntoView({ behavior: "smooth" });
  }, [messages, busy]);

  async function send(e) {
    e.preventDefault();
    const text = input.trim();
    if (!text || !bikeId || busy) return;

    const history = messages.slice(-10);
    setMessages((m) => [...m, { role: "user", text }]);
    setInput("");
    setBusy(true);

    try {
      const res = await fetch(`${API}/chat`, {
        method: "POST",
        headers: {
          "Content-Type": "application/json",
          Authorization: `Bearer ${getToken()}`,
        },
        body: JSON.stringify({ bikeId, message: text, history }),
      });
      const data = await res.json().catch(() => ({}));
      const reply = res.ok
        ? data.reply
        : data.error || "Something went wrong. Please try again.";
      setMessages((m) => [...m, { role: "model", text: reply }]);
    } catch {
      setMessages((m) => [
        ...m,
        { role: "model", text: "Couldn't reach the server. Please try again." },
      ]);
    } finally {
      setBusy(false);
    }
  }

  return (
    <div className="chat">
      <p className="eyebrow">Ask about this bike</p>

      <div className="chat-log">
        {messages.length === 0 && (
          <p className="muted">
            Ask anything about this bike, such as "Is it good for city riding?"
          </p>
        )}
        {messages.map((m, i) => (
          <div key={i} className={`chat-msg ${m.role}`}>
            {m.text}
          </div>
        ))}
        {busy && <div className="chat-msg model">Thinking...</div>}
        <div ref={bottomRef} />
      </div>

      <form onSubmit={send} className="chat-form">
        <input
          value={input}
          onChange={(e) => setInput(e.target.value)}
          placeholder="Type a question..."
          disabled={!bikeId || busy}
        />
        <button className="cta" type="submit" disabled={!bikeId || busy || !input.trim()}>
          Send
        </button>
      </form>
    </div>
  );
}