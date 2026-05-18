import { useEffect, useState } from "react";
import ParkCard from "./ParkCard";
import { getParks } from "../services/parkService";
import { type ParkResponseDTO } from "../services/parkService";

export default function AdminParkList() {
  const [parks, setParks] = useState<ParkResponseDTO[]>([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    async function fetchParks() {
      try {
        const data = await getParks();
        setParks(data);
      } finally {
        setLoading(false);
      }
    }

    fetchParks();
  }, []);

  function handleDeletePark(parkId: number) {
    setParks((prevParks) =>
      prevParks.filter((park) => park.id !== parkId)
    );
  }
  if (loading) {
    return (
      <div className="p-6 text-gray-500">
        A carregar estacionamentos...
      </div>
    );
  }

  if (parks.length === 0) {
    return (
      <div className="p-6 text-gray-500">
        Não existem estacionamentos disponíveis.
      </div>
    );
  }

  return (
    <div className="bg-white rounded-3xl border border-gray-200 shadow-sm p-8">
      <h2 className="text-3xl font-bold text-green-800 mb-6">
        Todos os Estacionamentos
      </h2>

      <div className="flex flex-col gap-6">
        {parks.map((park) => (
          <ParkCard
            key={park.id}
            park={park}
            onDelete={handleDeletePark}
          />
        ))}
      </div>
    </div>
  );
}