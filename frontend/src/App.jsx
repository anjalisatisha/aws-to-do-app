import { useState, useEffect } from "react";

const API_URL = import.meta.env.VITE_API_URL || "http://localhost:3000";

export default function App() {
  const [todos, setTodos] = useState([]);
  const [input, setInput] = useState("");
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);

  useEffect(() => {
    fetchTodos();
  }, []);

  const fetchTodos = async () => {
    try {
      const res = await fetch(`${API_URL}/todos`);
      const data = await res.json();
      setTodos(data);
    } catch {
      setError("Failed to load todos");
    } finally {
      setLoading(false);
    }
  };

  const addTodo = async () => {
    if (!input.trim()) return;
    const res = await fetch(`${API_URL}/todos`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ title: input }),
    });
    const todo = await res.json();
    setTodos([...todos, todo]);
    setInput("");
  };

  const toggleTodo = async (todo) => {
    const res = await fetch(`${API_URL}/todos/${todo.id}`, {
      method: "PUT",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ completed: !todo.completed }),
    });
    const updated = await res.json();
    setTodos(todos.map((t) => (t.id === todo.id ? updated : t)));
  };

  const deleteTodo = async (id) => {
    await fetch(`${API_URL}/todos/${id}`, { method: "DELETE" });
    setTodos(todos.filter((t) => t.id !== id));
  };

  return (
    <div style={{ maxWidth: 600, margin: "60px auto", fontFamily: "system-ui, sans-serif", padding: "0 20px" }}>
      <h1 style={{ fontSize: 32, fontWeight: 700, marginBottom: 8 }}>Todo App</h1>
      <p style={{ color: "#666", marginBottom: 32 }}>Built with Java Lambda + DynamoDB + React on AWS</p>

      <div style={{ display: "flex", gap: 8, marginBottom: 32 }}>
        <input
          value={input}
          onChange={(e) => setInput(e.target.value)}
          onKeyDown={(e) => e.key === "Enter" && addTodo()}
          placeholder="Add a new todo..."
          style={{
            flex: 1, padding: "10px 14px", fontSize: 16,
            border: "1px solid #ddd", borderRadius: 8, outline: "none"
          }}
        />
        <button
          onClick={addTodo}
          style={{
            padding: "10px 20px", background: "#2563eb", color: "white",
            border: "none", borderRadius: 8, fontSize: 16, cursor: "pointer"
          }}
        >
          Add
        </button>
      </div>

      {loading && <p style={{ color: "#999" }}>Loading...</p>}
      {error && <p style={{ color: "red" }}>{error}</p>}

      <ul style={{ listStyle: "none", padding: 0, margin: 0 }}>
        {todos.map((todo) => (
          <li
            key={todo.id}
            style={{
              display: "flex", alignItems: "center", gap: 12,
              padding: "12px 16px", marginBottom: 8,
              background: "#f9fafb", borderRadius: 8, border: "1px solid #e5e7eb"
            }}
          >
            <input
              type="checkbox"
              checked={todo.completed}
              onChange={() => toggleTodo(todo)}
              style={{ width: 18, height: 18, cursor: "pointer" }}
            />
            <span style={{
              flex: 1, fontSize: 16,
              textDecoration: todo.completed ? "line-through" : "none",
              color: todo.completed ? "#9ca3af" : "#111"
            }}>
              {todo.title}
            </span>
            <button
              onClick={() => deleteTodo(todo.id)}
              style={{
                background: "none", border: "none", color: "#ef4444",
                fontSize: 18, cursor: "pointer", padding: "0 4px"
              }}
            >
              ×
            </button>
          </li>
        ))}
      </ul>

      {!loading && todos.length === 0 && (
        <p style={{ textAlign: "center", color: "#9ca3af", marginTop: 40 }}>
          No todos yet. Add one above!
        </p>
      )}
    </div>
  );
}
