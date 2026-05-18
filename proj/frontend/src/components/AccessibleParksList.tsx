import { useEffect, useState } from "react";
import { MapPin, ParkingCircle, Trash2 } from "lucide-react";

import {
  getAccessibleParks,
  removeMyAccess,
} from "../services/parkManagementService";

import type { OccupancySummaryDTO } from "../types/occupancy";

export default function AccessibleParksList() {
  const [parks, setParks] = useState<OccupancySummaryDTO[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  async function loadParks() {
    try {
      setLoading(true);
      setError(null);

      const data = await getAccessibleParks();
      setParks(data);
    } catch {
      setError("Erro ao carregar parques acessíveis.");
    } finally {
      setLoading(false);
    }
  }

  async function handleRemoveAccess(parkId: number) {
    try {
      setError(null);

      await removeMyAccess(parkId);
      await loadParks();
    } catch {
      setError("Erro ao remover o seu acesso ao parque.");
    }
  }

  useEffect(() => {
    void loadParks();
  }, []);

  return (
    <div className="rounded-2xl border border-gray-200 bg-white p-6 shadow-sm">
      <div className="mb-6 flex items-center justify-between">
        <div className="flex items-center gap-3">
          <div className="flex h-10 w-10 items-center justify-center rounded-xl bg-emerald-100">
            <ParkingCircle className="h-5 w-5 text-emerald-700" />
          </div>

          <h2 className="text-xl font-semibold text-emerald-800">
            Parques com Acesso
          </h2>
        </div>
      </div>

      {loading && <p className="text-gray-500">A carregar...</p>}

      {error && <p className="text-red-500">{error}</p>}

      {!loading && !error && parks.length === 0 && (
        <div className="rounded-xl bg-gray-50 py-12 text-center">
          <ParkingCircle className="mx-auto h-12 w-12 text-gray-400" />
          <p className="mt-2 text-gray-500">
            Nenhum parque acessível
          </p>
          <p className="text-sm text-gray-400">
            Ainda não tem acesso a nenhum parque privado.
          </p>
        </div>
      )}

      {!loading && !error && parks.length > 0 && (
        <div className="space-y-3">
          {parks.map((park) => (
            <div
              key={park.id}
              className="flex items-center justify-between rounded-xl border border-gray-100 p-4 hover:bg-gray-50"
            >
              <div>
                <p className="font-medium text-gray-800">
                  {park.name}
                </p>

                {park.address && (
                  <p className="mt-1 flex items-center gap-1 text-sm text-gray-500">
                    <MapPin className="h-4 w-4" />
                    {park.address}
                  </p>
                )}
              </div>

              <button
                type="button"
                onClick={() => void handleRemoveAccess(park.id)}
                className="rounded-lg p-2 text-red-500 transition hover:bg-red-50"
                title="Remover acesso"
              >
                <Trash2 className="h-4 w-4" />
              </button>
            </div>
          ))}
        </div>
      )}
    </div>
  );
}