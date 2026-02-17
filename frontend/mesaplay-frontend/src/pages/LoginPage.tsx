import { FormEvent, useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import { login } from "../features/auth/authApi";
import { setSession } from "../features/auth/session";
import type { AuthResponse } from "../features/auth/types";

export function LoginPage() {
  const navigate = useNavigate();
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [restauranteCodigo, setRestauranteCodigo] = useState("MUNDOCARTA");
  const [codigoNoche, setCodigoNoche] = useState("NOCHE123");
  const [result, setResult] = useState<AuthResponse | null>(null);
  const [error, setError] = useState<string | null>(null);
  const [loading, setLoading] = useState(false);

  async function onSubmit(event: FormEvent) {
    event.preventDefault();
    setLoading(true);
    setError(null);
    try {
      const response = await login({ email, password, restauranteCodigo, codigoNoche });
      setSession(response);
      setResult(response);
      navigate("/dashboard");
    } catch (err) {
      setError(err instanceof Error ? err.message : "Error desconocido");
      setResult(null);
    } finally {
      setLoading(false);
    }
  }

  return (
    <section className="panel">
      <h2>Login Jugador</h2>
      <form onSubmit={onSubmit} className="form-grid">
        <label>
          Email
          <input value={email} onChange={(e) => setEmail(e.target.value)} type="email" required />
        </label>
        <label>
          Password
          <input value={password} onChange={(e) => setPassword(e.target.value)} type="password" required />
        </label>
        <label>
          Codigo restaurante
          <input value={restauranteCodigo} onChange={(e) => setRestauranteCodigo(e.target.value)} required />
        </label>
        <label>
          Codigo noche
          <input value={codigoNoche} onChange={(e) => setCodigoNoche(e.target.value)} required />
        </label>
        <button disabled={loading} type="submit">
          {loading ? "Ingresando..." : "Ingresar"}
        </button>
      </form>

      {error && <p className="error">{error}</p>}
      {result && <pre>{JSON.stringify(result, null, 2)}</pre>}

      <div className="auth-links">
        <Link to="/register">No tienes cuenta? Registrate</Link>
        <Link to="/forgot-password">Olvidaste tu password?</Link>
      </div>
    </section>
  );
}
