import { FormEvent, useState } from "react";
import { Link } from "react-router-dom";
import { forgotPassword } from "../features/auth/authApi";
import type { ForgotPasswordResponse } from "../features/auth/types";

export function ForgotPasswordPage() {
  const [email, setEmail] = useState("");
  const [result, setResult] = useState<ForgotPasswordResponse | null>(null);
  const [error, setError] = useState<string | null>(null);
  const [loading, setLoading] = useState(false);

  async function onSubmit(event: FormEvent) {
    event.preventDefault();
    setLoading(true);
    setError(null);
    try {
      const response = await forgotPassword({ email });
      setResult(response);
    } catch (err) {
      setError(err instanceof Error ? err.message : "Error desconocido");
      setResult(null);
    } finally {
      setLoading(false);
    }
  }

  return (
    <section className="panel">
      <h2>Recuperar Password</h2>
      <form onSubmit={onSubmit} className="form-grid">
        <label>
          Email
          <input value={email} onChange={(e) => setEmail(e.target.value)} type="email" required />
        </label>
        <button disabled={loading} type="submit">
          {loading ? "Enviando..." : "Solicitar recuperacion"}
        </button>
      </form>

      {error && <p className="error">{error}</p>}
      {result && <pre>{JSON.stringify(result, null, 2)}</pre>}

      <div className="auth-links">
        <Link to="/login">Volver a login</Link>
        <Link to="/register">Crear cuenta</Link>
      </div>
    </section>
  );
}
