import { useEffect, useState } from "react";
import { Outlet, useOutletContext } from "react-router-dom";

import Navbar from "./Navbar";
import ManagerSidebar from "./ManagerSidebar";
import { checkAuth } from "../services/authService";
import type { AuthUser } from "../routes/ProtectedRoute.tsx";

export default function ManagerLayout() {
  const initialUser = useOutletContext<AuthUser>();

  const [user, setUser] = useState<AuthUser | null>(initialUser);
  const [loadingUser, setLoadingUser] = useState(false);

  async function loadUser() {
    try {
      setLoadingUser(true);

      const authenticatedUser = (await checkAuth()) as AuthUser;

      setUser(authenticatedUser);
    } catch {
      setUser(null);
    } finally {
      setLoadingUser(false);
    }
  }

  useEffect(() => {
    void loadUser();
    
    window.addEventListener("authChanged", loadUser);

    return () => {
      window.removeEventListener("authChanged", loadUser);
    };
  }, []);

  if (loadingUser) {
    return (
      <div className="flex min-h-screen items-center justify-center bg-bg text-text-subtle">
        A carregar...
      </div>
    );
  }

  if (!user) {
    return (
      <div className="flex min-h-screen items-center justify-center bg-bg text-text-subtle">
        Não foi possível carregar o utilizador.
      </div>
    );
  }

  return (
    <div className="flex flex-col h-screen">
      <Navbar
        role="MANAGER"
        parkName={user?.park?.name}
        userEmail={user?.email}
      />

      <div className="flex flex-1 overflow-hidden">
        <ManagerSidebar
          isPrivatePark={user.park?.visibility === "PRIVATE"}
          parkId={user?.park?.id}
        />

        <main className="flex-1 overflow-y-auto p-6 bg-bg">
          {user?.park ? (
            <Outlet context={user} />
          ) : (
            <div className="flex items-center justify-center h-full text-text-subtle">
              Crie um estacionamento para ver os detalhes.
            </div>
          )}
        </main>
      </div>
    </div>
  );
}