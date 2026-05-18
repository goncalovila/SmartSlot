import { useEffect, useState } from "react";
import { Navigate, Outlet, useSearchParams } from "react-router-dom";
import { validateInviteToken } from "../services/invitationService";

export default function ManagerParkTokenRoute() {
  const [searchParams] = useSearchParams();
  const token = searchParams.get("token");

  const [isTokenValid, setIsTokenValid] = useState<boolean | null>(null);

  useEffect(() => {
    async function verifyToken() {
      if (!token) {
        setIsTokenValid(false);
        return;
      }

      try {
        const response = await validateInviteToken(token);

        setIsTokenValid(response.valid);
      } catch {
        setIsTokenValid(false);
      }
    }

    verifyToken();
  }, [token]);

  if (isTokenValid === null) {
    return <p>A validar acesso...</p>;
  }

  if (!isTokenValid) {
    return <Navigate to="/login" replace />;
  }

  return <Outlet context={{ token }} />;
}