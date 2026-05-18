import { useEffect, useState } from "react";
import { Car, Plus, BadgeCheck, X, Check, Trash2 } from "lucide-react";

import {
  getVehicles,
  addVehicle,
  deleteVehicle,
  type VehicleResponseDTO,
  type CreateVehicleDTO,
} from "../services/userService";

export default function ClientVehiclesCard() {
  const [vehicles, setVehicles] = useState<VehicleResponseDTO[]>([]);
  const [loading, setLoading] = useState(true);

  const [isModalOpen, setIsModalOpen] = useState(false);
  const [vehicleData, setVehicleData] = useState<CreateVehicleDTO>({
    licensePlate: "",
  });

  const [saving, setSaving] = useState(false);
  const [errorMessage, setErrorMessage] = useState("");

  useEffect(() => {
    async function loadVehicles() {
      try {
        const data = await getVehicles();
        setVehicles(data);
      } finally {
        setLoading(false);
      }
    }

    loadVehicles();
  }, []);

  async function handleAddVehicle(e: React.FormEvent) {
    e.preventDefault();

    try {
      setSaving(true);
      setErrorMessage("");

      const newVehicle = await addVehicle({
        licensePlate: vehicleData.licensePlate.trim(),
      });

      setVehicles((prev) => [...prev, newVehicle]);

      setVehicleData({
        licensePlate: "",
      });

      setIsModalOpen(false);
    } catch (error: any) {
      setErrorMessage(
        error?.response?.data?.message ||
          error?.message ||
          "Erro ao adicionar veículo."
      );
    } finally {
      setSaving(false);
    }
  }

  async function handleDeleteVehicle(vehicleId: number) {
    try {
      await deleteVehicle(vehicleId);

      setVehicles((prev) =>
        prev.filter((vehicle) => vehicle.id !== vehicleId)
      );
    } catch (error) {
      console.error(error);
    }
  }

  return (
    <>
      <section className="rounded-2xl bg-white p-8 shadow-sm border border-border">
        <div className="mb-8 flex items-center justify-between">
          <div className="flex items-center gap-3">
            <Car className="h-7 w-7 text-primary" />

            <h2 className="text-2xl font-bold text-primary">
              Os Meus Veículos
            </h2>
          </div>

          <button
            type="button"
            onClick={() => setIsModalOpen(true)}
            className="flex items-center gap-2 rounded-xl bg-primary px-5 py-3 font-semibold text-white transition hover:bg-primary-hover"
          >
            <Plus size={20} />
            Adicionar Veículo
          </button>
        </div>

        {loading ? (
          <p className="font-medium text-text-subtle">
            A carregar veículos...
          </p>
        ) : vehicles.length === 0 ? (
          <div className="rounded-2xl border border-dashed border-border p-6 text-center">
            <p className="font-semibold text-text">
              Ainda não tem veículos associados.
            </p>

            <p className="mt-1 text-sm text-text-subtle">
              Quando adicionar veículos, eles irão aparecer aqui.
            </p>
          </div>
        ) : (
          <div className="space-y-4">
            {vehicles.map((vehicle) => (
              <div
                key={vehicle.id}
                className="flex items-center justify-between rounded-2xl border border-border bg-background px-5 py-4"
              >
                <div className="flex items-center gap-4">
                  <div className="flex h-12 w-12 items-center justify-center rounded-xl bg-primary-subtle text-primary">
                    <Car size={24} />
                  </div>

                  <div>
                    <p className="text-sm font-semibold text-text-subtle">
                      Matrícula
                    </p>

                    <p className="text-xl font-bold text-text">
                      {vehicle.licensePlate}
                    </p>
                  </div>
                </div>

                <div className="flex items-center gap-4">
                  <div className="flex items-center gap-2 font-semibold text-primary">
                    <BadgeCheck size={20} />
                    Registado
                  </div>

                  <button
                    type="button"
                    onClick={() => handleDeleteVehicle(vehicle.id)}
                    className="flex h-11 w-11 items-center justify-center rounded-xl bg-red-50 text-red-600 transition hover:bg-red-100"
                  >
                    <Trash2 size={20} />
                  </button>
                </div>
              </div>
            ))}
          </div>
        )}
      </section>

      {isModalOpen && (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/45 px-4">
          <div className="w-full max-w-xl rounded-3xl bg-white p-8 shadow-2xl">
            <div className="mb-7 flex items-start justify-between">
              <div className="flex items-center gap-4">
                <div className="flex h-16 w-16 items-center justify-center rounded-full bg-primary text-white">
                  <Car size={32} />
                </div>

                <div>
                  <h2 className="text-3xl font-bold text-primary">
                    Novo Veículo
                  </h2>

                  <p className="mt-1 text-lg text-text-subtle">
                    Adicione uma matrícula à sua conta
                  </p>
                </div>
              </div>

              <button
                type="button"
                onClick={() => setIsModalOpen(false)}
                className="text-gray-400 transition hover:text-gray-700"
              >
                <X size={26} />
              </button>
            </div>

            <form onSubmit={handleAddVehicle} className="space-y-5">
              <div>
                <label className="mb-2 block text-lg font-semibold text-gray-700">
                  Matrícula
                </label>

                <div className="flex items-center gap-3 rounded-2xl border border-gray-300 px-4 py-4 focus-within:border-primary">
                  <Car size={22} className="text-gray-400" />

                  <input
                    type="text"
                    value={vehicleData.licensePlate}
                    onChange={(e) => {
                      let value = e.target.value
                        .toUpperCase()
                        .replace(/[^A-Z0-9]/g, "");

                      if (value.length > 6) {
                        value = value.slice(0, 6);
                      }

                      if (value.length > 4) {
                        value = `${value.slice(0, 2)}-${value.slice(2, 4)}-${value.slice(4)}`;
                      } else if (value.length > 2) {
                        value = `${value.slice(0, 2)}-${value.slice(2)}`;
                      }

                      setVehicleData({
                        licensePlate: value,
                      });
                    }}
                    placeholder="AA-00-BB"
                    maxLength={8}
                    pattern="[A-Z0-9]{2}-[A-Z0-9]{2}-[A-Z0-9]{2}"
                    className="w-full bg-transparent text-lg font-semibold text-gray-900 outline-none placeholder:text-gray-400"
                    required
                  />
                </div>
              </div>

              {errorMessage && (
                <div className="rounded-2xl border border-red-200 bg-red-50 px-4 py-3 text-sm font-semibold text-red-600">
                  {errorMessage}
                </div>
              )}

              <button
                type="submit"
                disabled={saving}
                className="mt-4 flex w-full items-center justify-center gap-3 rounded-2xl bg-primary px-6 py-4 text-lg font-bold text-white transition hover:bg-primary-hover disabled:opacity-60"
              >
                <Check size={22} />
                {saving ? "A adicionar..." : "Adicionar Veículo"}
              </button>
            </form>
          </div>
        </div>
      )}
    </>
  );
}