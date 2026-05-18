import { useEffect, useState } from "react";
import { Navigate, Outlet } from "react-router-dom";
import { checkAuth } from "../services/authService";
import type { Visibility } from "../types/subscription";

export type AuthUser = {
  name: string;
  email: string;
  authorities: string[];
  park: {
    id: number;
    name: string;
    visibility: Visibility;
  } | null;
};

type ProtectedRouteProps = {
  allowedRoles?: string[];
};

export default function ProtectedRoute({ allowedRoles }: ProtectedRouteProps) {
  const [user, setUser] = useState<AuthUser | null>(null);
  const [isLoading, setIsLoading] = useState(true);

  useEffect(() => {
    async function verifyAuth() {
      try {
        const authenticatedUser = (await checkAuth()) as AuthUser;
        
        setUser(authenticatedUser);
      } catch {
        setUser(null);
      } finally {
        setIsLoading(false);
      }
    }

    verifyAuth();
  }, []);

  if (isLoading) {
    return <p>A verificar autenticação...</p>;
  }

  if (!user) {
    return <Navigate to="/login" replace />;
  }

  if (
    allowedRoles &&
    !allowedRoles.some((role) => user.authorities.includes(`ROLE_${role}`))
  ) {
    return <Navigate to="/login" replace />;
  }

  return <Outlet context={user} />;
}
