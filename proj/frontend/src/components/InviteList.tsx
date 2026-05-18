import { useEffect, useState } from "react";
import { ArrowLeft } from "lucide-react";
import { useNavigate } from "react-router-dom";

import InviteItem from "./InviteItem";

import {
  getInvites,
  type SendInviteDTO,
} from "../services/invitationService";

export default function InviteList() {
  const navigate = useNavigate();
  const [invites, setInvites] = useState<SendInviteDTO[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  async function loadInvites() {
    try {
      setLoading(true);
      setError(null);

      const response = await getInvites();

      setInvites(response);
    } catch (err) {
      setError(
        err instanceof Error
          ? err.message
          : "Erro ao carregar convites."
      );
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    loadInvites();
  }, []);

  return (
    <section className="rounded-3xl border border-gray-200 bg-white p-8 shadow-sm">
      <div className="mb-8 flex items-start justify-between">
        <div>
          <h2 className="text-3xl font-bold text-emerald-800">
            Todos os Convites
          </h2>

          <p className="mt-2 text-gray-500">
            Lista de convites enviados para gestores.
          </p>
        </div>

        <button
          type="button"
          onClick={() => navigate("/adminPage")}
          className="flex items-center gap-2 rounded-2xl border border-gray-200 bg-white px-4 py-3 text-sm font-semibold text-gray-700 shadow-sm transition hover:bg-gray-50"
        >
          <ArrowLeft className="h-5 w-5" />
          Voltar
        </button>
      </div>

      {loading && (
        <p className="text-gray-400">
          A carregar convites...
        </p>
      )}

      {error && (
        <p className="font-medium text-red-500">
          {error}
        </p>
      )}

      {!loading && !error && invites.length === 0 && (
        <div className="rounded-2xl bg-gray-50 py-16 text-center">
          <p className="text-lg font-medium text-gray-500">
            Ainda não existem convites.
          </p>
        </div>
      )}

      {!loading && !error && invites.length > 0 && (
        <div className="space-y-6">
          {invites.map((invite) => (
            <InviteItem
              key={invite.id}
              invite={invite}
            />
          ))}
        </div>
      )}
    </section>
  );
}