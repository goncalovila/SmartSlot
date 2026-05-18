import { MapPin, User, Settings, LogOut } from "lucide-react";
import { useNavigate, useLocation } from "react-router-dom";
import { logoutUser } from "../services/authService";

export type Role = "ADMIN" | "MANAGER" | "CLIENT" | null;

type NavbarProps = {
  role: Role;
  username?: string;
  parkName?: string;
  userEmail?: string;
};

export default function Navbar({
  role,
  username,
  parkName,
  userEmail,
}: NavbarProps) {
  const navigate = useNavigate();
  const location = useLocation();

  async function handleLogout() {
    await logoutUser();

    window.dispatchEvent(new Event("authChanged"));
    
    navigate("/", { replace: true });
  }

  const isAdmin = role === "ADMIN";

  const displayName =
  role === "CLIENT" ? username :
  role === "MANAGER" ? parkName :
  ""; 

  return (
    <header className="h-16 bg-surface border-b border-border flex items-center justify-between px-6">
      <div className="flex items-center gap-3">
        <div className="w-10 h-10 rounded-xl bg-primary flex items-center justify-center text-white">
          <MapPin size={22} />
        </div>

        <span className="text-xl font-semibold text-primary">
          SmartSlot
        </span>
      </div>

      {role === "CLIENT" ? (
        <div className="flex items-center justify-center gap-6">
          <button
            type="button"
            onClick={() => navigate("/")}
            className={`pb-1 font-semibold transition ${
              location.pathname === "/"
                ? "text-primary border-b-2 border-primary"
                : "text-text-muted hover:text-primary"
            }`}
          >
            Dashboard
          </button>

          <button
            type="button"
            onClick={() => navigate("/client/subscriptions")}
            className={`pb-1 font-semibold transition ${
              location.pathname === "/client/subscriptions"
                ? "text-primary border-b-2 border-primary"
                : "text-text-muted hover:text-primary"
            }`}
          >
            Subscrições
          </button>

          <button
            type="button"
            onClick={() => navigate("/client/private/parks")}
            className={`pb-1 font-semibold transition ${
              location.pathname === "/client/private/parks"
                ? "text-primary border-b-2 border-primary"
                : "text-text-muted hover:text-primary"
            }`}
          >
            Parques privados
          </button>
        </div>
      ) : (
        <div className="text-center">
          <p className="text-primary font-semibold border-b-2 border-primary pb-1">
            Dashboard
          </p>
        </div>
      )}

      <div className="flex items-center gap-4">
          {!role ? (
            <button
              type="button"
              onClick={() => navigate("/login")}
              className="px-5 py-2 rounded-xl bg-primary text-white font-semibold hover:bg-primary-hover transition"
            >
              Iniciar Sessão
            </button>
          ) : isAdmin ? (
          <>
            <div className="text-right">
              <p className="text-sm font-semibold text-primary">
                Administração Central
              </p>
            </div>

            <button
              type="button"
              onClick={handleLogout}
              className="px-5 py-2 rounded-xl bg-primary text-white font-semibold hover:bg-primary-hover transition"
            >
              <LogOut size={20} />
            </button>
          </>
        ) : (
          <>
            <div className="text-right">
              <p className="text-sm font-semibold text-primary">
                {displayName}
              </p>

              <p className="text-xs text-text-subtle">
                {userEmail}
              </p>
            </div>

            <div className="relative group">
              <button
                type="button"
                onClick={() => navigate("/userAccount")}
                className="w-10 h-10 rounded-full bg-primary flex items-center justify-center text-white"
              >
                <User size={20} />
              </button>

              <div className="absolute right-0 top-10 pt-2 w-60 bg-surface rounded-xl shadow-lg border border-border opacity-0 invisible group-hover:opacity-100 group-hover:visible transition z-50">
                <button
                  type="button"
                  onClick={() => navigate("/userAccount")}
                  className="w-full flex items-center gap-3 px-4 py-3 text-text font-semibold hover:bg-primary-subtle"
                >
                  <Settings size={20} />
                  Ver Perfil
                </button>

                <div className="border-t border-border" />

                <button
                  type="button"
                  onClick={handleLogout}
                  className="w-full flex items-center gap-3 px-4 py-3 text-primary font-semibold hover:bg-primary-subtle"
                >
                  <LogOut size={20} />
                  Sair
                </button>
              </div>
            </div>
          </>
        )}
      </div>
    </header>
  );
}