import { useEffect, useState } from "react";
import { Users, Trash2, UserPlus } from "lucide-react";
import { getAuthorizedClients, removeAuthorizedClient } from "../services/parkManagementService";
import type { AuthorizedClientDTO } from "../types/clientAuthorization";
import AddAuthorizedClientModal from "./AddAuthorizedClientModal";

type AuthorizedClientsListProps = {
  parkId: number;
};

export default function AuthorizedClientsList({ parkId }: AuthorizedClientsListProps) {
  const [clients, setClients] = useState<AuthorizedClientDTO[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [isModalOpen, setIsModalOpen] = useState(false);

  async function loadClients() {
    try {
      setLoading(true);
      setError(null);
      const data = await getAuthorizedClients();
      setClients(data);
    } catch (err) {
      setError("Erro ao carregar clientes autorizados.");
    } finally {
      setLoading(false);
    }
  }

  async function handleRemove(clientId: number) {
    try {
      await removeAuthorizedClient(clientId);
      await loadClients();
    } catch {
      setError("Erro ao remover cliente.");
    }
  }

  useEffect(() => {
    loadClients();
  }, [parkId]);

  return (
    <>
      <div className="rounded-2xl border border-gray-200 bg-white p-6 shadow-sm">
        <div className="flex items-center justify-between mb-6">
          <div className="flex items-center gap-3">
            <div className="flex h-10 w-10 items-center justify-center rounded-xl bg-emerald-100">
              <Users className="h-5 w-5 text-emerald-700" />
            </div>
            <h2 className="text-xl font-semibold text-emerald-800">Clientes Autorizados</h2>
          </div>
          <button
            onClick={() => setIsModalOpen(true)}
            className="flex items-center gap-2 rounded-xl bg-emerald-600 px-4 py-2 text-sm font-semibold text-white transition hover:bg-emerald-700"
          >
            <UserPlus className="h-4 w-4" />
            Adicionar Cliente
          </button>
        </div>

        {loading && <p className="text-gray-500">A carregar...</p>}
        {error && <p className="text-red-500">{error}</p>}

        {!loading && !error && clients.length === 0 && (
          <div className="rounded-xl bg-gray-50 py-12 text-center">
            <Users className="mx-auto h-12 w-12 text-gray-400" />
            <p className="mt-2 text-gray-500">Nenhum cliente autorizado</p>
            <p className="text-sm text-gray-400">Adicione clientes por email para acederem ao parque privado</p>
          </div>
        )}

        {!loading && !error && clients.length > 0 && (
          <div className="space-y-3">
            {clients.map((client) => (
              <div key={client.id} className="flex items-center justify-between rounded-xl border border-gray-100 p-4 hover:bg-gray-50">
                <div>
                  <p className="font-medium text-gray-800">{client.name}</p>
                  <p className="text-sm text-gray-500">{client.email}</p>
                </div>
                <button
                  onClick={() => handleRemove(client.id)}
                  className="rounded-lg p-2 text-red-500 transition hover:bg-red-50"
                >
                  <Trash2 className="h-4 w-4" />
                </button>
              </div>
            ))}
          </div>
        )}
      </div>

      <AddAuthorizedClientModal
        isOpen={isModalOpen}
        onClose={() => setIsModalOpen(false)}
        onSuccess={loadClients}
      />
    </>
  );
}
