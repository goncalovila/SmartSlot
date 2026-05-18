import { useState } from "react";
import { Clock, MapPin, Mail, Euro, Trash2 } from "lucide-react";
import { type ParkResponseDTO, deletePark } from "../services/parkService";

type ParkCardProps= {
  park: ParkResponseDTO;
  onDelete?: (parkId: number) => void;
}

export default function ParkCard({
  park,
  onDelete,
}: ParkCardProps) {
  const [loading, setLoading] = useState(false);

  async function handleDelete() {
    const confirmDelete = window.confirm(
      `Tem a certeza que pretende remover o parque "${park.name}"?`
    );

    if (!confirmDelete) return;

    try {
      setLoading(true);

      await deletePark(park.id);

      onDelete?.(park.id);
    } finally {
      setLoading(false);
    }
  }

  return (
    <div className="border border-gray-200 rounded-2xl p-6 bg-white shadow-sm">
      <div className="flex justify-between gap-6">
        <div>
          <h3 className="text-xl font-semibold text-green-800">
            {park.name}
          </h3>

          <div className="flex items-center gap-2 mt-2 text-gray-600">
            <MapPin size={18} />
            <span>{park.address}</span>
          </div>
        </div>

        <div className="text-right">
          <p className="text-gray-500">Gestor</p>

          <div className="flex items-center justify-end gap-2 text-green-800">
            <Mail size={16} />
            <span>{park.manager_email}</span>
          </div>
        </div>
      </div>

      <div className={`grid gap-4 mt-6 ${park.subscriptionValue > 0 ? "grid-cols-2" : "grid-cols-1"}`}>
        <div className="bg-gray-50 rounded-xl p-4">
          <div className="flex items-center gap-2 text-gray-500">
            <Clock size={16} />
            <span>Horário</span>
          </div>

          <p className="mt-2 text-lg font-medium text-green-800">
            {park.openTime} - {park.closureTime}
          </p>
        </div>

        {park.subscriptionValue > 0 && (
        <div className="bg-gray-50 rounded-xl p-4">
            <div className="flex items-center gap-2 text-gray-500">
            <Euro size={16} />
            <span>Subscrição</span>
            </div>

            <p className="mt-2 text-lg font-medium text-green-800">
            {park.subscriptionValue.toFixed(2)} €
            </p>
        </div>
        )}

      </div>

      <div className="flex justify-end mt-6">
        <button
          onClick={handleDelete}
          disabled={loading}
          className="flex items-center gap-2 px-5 py-3 border border-red-300 text-red-600 rounded-xl hover:bg-red-50 transition disabled:opacity-50 disabled:cursor-not-allowed"
        >
          <Trash2 size={18} />

          {loading
            ? "A remover..."
            : "Remover Estacionamento"}
        </button>
      </div>
    </div>
  );
}