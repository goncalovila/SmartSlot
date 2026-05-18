import { useEffect, useState } from "react";
import { Outlet } from "react-router-dom";

import Navbar from "./Navbar";
import { checkAuth } from "../services/authService";
import type { AuthUser } from "../routes/ProtectedRoute";

export type ClientLayoutContext = {
  user: AuthUser | null;
  isClientAuthenticated: boolean;
};

export default function ClientLayout() {
  const [user, setUser] = useState<AuthUser | null>(null);
  const [loadingUser, setLoadingUser] = useState(true);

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

  const isClientAuthenticated =
    user?.authorities.includes("ROLE_CLIENT") ?? false;

  if (loadingUser) {
    return (
      <div className="flex min-h-screen items-center justify-center bg-bg text-text-subtle">
        A carregar...
      </div>
    );
  }

  return (
    <div className="flex min-h-screen flex-col bg-bg">
      <Navbar
        role={isClientAuthenticated ? "CLIENT" : null}
        username={user?.name}
        userEmail={user?.email}
      />

      <Outlet
        context={{
          user,
          isClientAuthenticated,
        }}
      />
    </div>
  );
}