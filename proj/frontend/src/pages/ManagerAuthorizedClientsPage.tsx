import { useOutletContext } from "react-router-dom";
import { Lock } from "lucide-react";
import AuthorizedClientsList from "../components/AuthorizedClientsList";
import type { AuthUser } from "../routes/ProtectedRoute";

export default function ManagerAuthorizedClientsPage() {
  const user  = useOutletContext<AuthUser>();

  if(!user.park) return;

  return (
    <div className="mx-auto max-w-5xl space-y-8">
      <header className="rounded-2xl border border-gray-200 bg-white p-6 shadow-sm">
        <div className="flex items-center gap-4">
          <div className="flex h-14 w-14 items-center justify-center rounded-2xl bg-emerald-100">
            <Lock className="h-7 w-7 text-emerald-700" />
          </div>

          <div>
            <h1 className="text-2xl font-bold text-emerald-900">
              Acesso Privado
            </h1>
          </div>
        </div>
      </header>

      <section>
        <AuthorizedClientsList parkId={user.park.id} />
      </section>
    </div>
  );
}