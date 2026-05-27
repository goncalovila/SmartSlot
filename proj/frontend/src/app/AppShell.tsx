import { useEffect, useState, type FormEvent } from "react";
import { MapPin, Mail, Lock, AlertCircle } from "lucide-react";

import MobileManagerLayout from "../layouts/MobileManagerLayout";
import MobileClientLayout from "../layouts/MobileClientLayout";
import { checkAuth, loginUser } from "../services/authService";
import type { AuthUser } from "../routes/ProtectedRoute";

// ─── Auth state machine ──────────────────────────────────────────────────────

type AppState =
  | { status: "loading" }
  | { status: "unauthenticated" }
  | { status: "authenticated"; user: AuthUser };

// ─── Loading screen ──────────────────────────────────────────────────────────

function LoadingScreen() {
  return (
    <div className="flex min-h-screen flex-col items-center justify-center gap-4 bg-bg">
      <div className="w-12 h-12 rounded-2xl bg-primary flex items-center justify-center text-white">
        <MapPin size={24} />
      </div>
      <div className="w-6 h-6 animate-spin rounded-full border-2 border-gray-200 border-t-primary" />
    </div>
  );
}

// ─── Unsupported role screen (ADMIN has no mobile view) ──────────────────────

function UnsupportedRoleScreen({ onLogout }: { onLogout: () => void }) {
  return (
    <div className="flex min-h-screen flex-col items-center justify-center gap-6 bg-bg p-6 text-center">
      <div className="w-12 h-12 rounded-2xl bg-primary flex items-center justify-center text-white">
        <MapPin size={24} />
      </div>
      <div>
        <h1 className="text-xl font-bold text-primary">SmartSlot</h1>
        <p className="mt-2 text-sm text-text-muted">
          A aplicação móvel não está disponível para administradores.
          <br />
          Aceda à versão web para continuar.
        </p>
      </div>
      <button type="button" onClick={onLogout} className="btn-sm">
        Terminar sessão
      </button>
    </div>
  );
}

// ─── Mobile login form ───────────────────────────────────────────────────────

function MobileLoginPage({ onSuccess }: { onSuccess: () => void }) {
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [error, setError] = useState<string | null>(null);
  const [loading, setLoading] = useState(false);

  async function handleSubmit(e: FormEvent) {
    e.preventDefault();
    setError(null);
    setLoading(true);
    try {
      await loginUser({ email, password });
      onSuccess();
    } catch {
      setError("Email ou password incorretos.");
    } finally {
      setLoading(false);
    }
  }

  return (
    <div className="flex min-h-screen flex-col items-center justify-center bg-bg p-6">
      <div className="w-full max-w-sm flex flex-col gap-8">

        {/* Logo */}
        <div className="flex flex-col items-center gap-3">
          <div className="w-16 h-16 rounded-2xl bg-primary flex items-center justify-center text-white shadow-sm">
            <MapPin size={32} />
          </div>
          <div className="text-center">
            <h1 className="text-2xl font-bold text-primary">SmartSlot</h1>
            <p className="text-sm text-text-muted mt-1">Gestão de estacionamento</p>
          </div>
        </div>

        {/* Form */}
        <form onSubmit={handleSubmit} className="flex flex-col gap-5">
          {error && (
            <div className="error-banner text-sm">
              <AlertCircle size={18} className="shrink-0" />
              {error}
            </div>
          )}

          <div className="flex flex-col gap-2">
            <label className="field-label text-base">Email</label>
            <div className="input-field">
              <Mail size={20} className="text-gray-400 shrink-0" />
              <input
                type="email"
                value={email}
                onChange={(e) => setEmail(e.target.value)}
                placeholder="email@exemplo.com"
                required
                autoComplete="email"
              />
            </div>
          </div>

          <div className="flex flex-col gap-2">
            <label className="field-label text-base">Password</label>
            <div className="input-field">
              <Lock size={20} className="text-gray-400 shrink-0" />
              <input
                type="password"
                value={password}
                onChange={(e) => setPassword(e.target.value)}
                placeholder="••••••••"
                required
                autoComplete="current-password"
              />
            </div>
          </div>

          <button type="submit" disabled={loading} className="btn-primary mt-2">
            {loading ? "A entrar..." : "Entrar"}
          </button>
        </form>
      </div>
    </div>
  );
}

// ─── AppShell ────────────────────────────────────────────────────────────────

export default function AppShell() {
  const [appState, setAppState] = useState<AppState>({ status: "loading" });

  useEffect(() => {
    let startY = 0;

    const onTouchStart = (e: TouchEvent) => {
      startY = e.touches[0]?.clientY ?? 0;
    };

    const preventBounce = (e: TouchEvent) => {
      const target = e.target as Element | null;
      const mainEl = target?.closest("main");

      // Outside main (topbar, bottombar) — always block
      if (!mainEl) {
        e.preventDefault();
        return;
      }

      const { scrollTop, scrollHeight, clientHeight } = mainEl;
      const currentY = e.touches[0]?.clientY ?? 0;
      const goingDown = currentY > startY; // finger down → trying to scroll past top
      const goingUp = currentY < startY;   // finger up → trying to scroll past bottom
      const atTop = scrollTop <= 0;
      const atBottom = scrollTop + clientHeight >= scrollHeight - 1;

      if (scrollHeight <= clientHeight || (goingDown && atTop) || (goingUp && atBottom)) {
        e.preventDefault();
      }
    };

    document.addEventListener("touchstart", onTouchStart, { passive: true });
    document.addEventListener("touchmove", preventBounce, { passive: false });

    return () => {
      document.removeEventListener("touchstart", onTouchStart);
      document.removeEventListener("touchmove", preventBounce);
    };
  }, []);

  async function refreshAuth() {
    try {
      const user = (await checkAuth()) as AuthUser | null;
      if (user) {
        setAppState({ status: "authenticated", user });
      } else {
        setAppState({ status: "unauthenticated" });
      }
    } catch {
      setAppState({ status: "unauthenticated" });
    }
  }

  async function handleLogout() {
    localStorage.removeItem("token");
    setAppState({ status: "unauthenticated" });
  }

  useEffect(() => {
    void refreshAuth();
    window.addEventListener("authChanged", refreshAuth);
    return () => window.removeEventListener("authChanged", refreshAuth);
  }, []);

  if (appState.status === "loading") {
    return <LoadingScreen />;
  }

  if (appState.status === "unauthenticated") {
    return <MobileLoginPage onSuccess={refreshAuth} />;
  }

  const { user } = appState;
  const isManager = user.authorities.includes("ROLE_MANAGER");
  const isClient = user.authorities.includes("ROLE_CLIENT");

  if (isManager) {
    return <MobileManagerLayout user={user} onLogout={handleLogout} />;
  }

  if (isClient) {
    return <MobileClientLayout user={user} isAuthenticated={true} onLogout={handleLogout} />;
  }

  return <UnsupportedRoleScreen onLogout={handleLogout} />;
}
