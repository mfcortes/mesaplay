import { useEffect, useState } from "react";
import { NavLink, Route, Routes } from "react-router-dom";
import { ProtectedRoute } from "./components/ProtectedRoute";
import { clearSession, getSession, onSessionChange } from "./features/auth/session";
import { DashboardPage } from "./pages/DashboardPage";
import { LoginPage } from "./pages/LoginPage";
import { RegisterPage } from "./pages/RegisterPage";
import { ForgotPasswordPage } from "./pages/ForgotPasswordPage";
import { CardsLabPage } from "./pages/CardsLabPage";

export function App() {
  const [isAuthenticated, setIsAuthenticated] = useState(Boolean(getSession()?.sessionToken));

  useEffect(() => {
    return onSessionChange(() => setIsAuthenticated(Boolean(getSession()?.sessionToken)));
  }, []);

  return (
    <div className="app-shell">
      <header className="topbar">
        <h1>MESAPLAY Front</h1>
        <nav>
          <NavLink to="/login">Login</NavLink>
          <NavLink to="/register">Registro</NavLink>
          <NavLink to="/forgot-password">Recuperar</NavLink>
          <NavLink to="/cards-lab">Cartas Lab</NavLink>
          <NavLink to="/dashboard">Dashboard</NavLink>
          {isAuthenticated && (
            <button
              type="button"
              className="topbar-button"
              onClick={() => {
                clearSession();
              }}
            >
              Salir
            </button>
          )}
        </nav>
      </header>

      <main className="page">
        <Routes>
          <Route path="/" element={<LoginPage />} />
          <Route path="/login" element={<LoginPage />} />
          <Route path="/register" element={<RegisterPage />} />
          <Route path="/forgot-password" element={<ForgotPasswordPage />} />
          <Route path="/cards-lab" element={<CardsLabPage />} />
          <Route
            path="/dashboard"
            element={
              <ProtectedRoute>
                <DashboardPage />
              </ProtectedRoute>
            }
          />
        </Routes>
      </main>
    </div>
  );
}
