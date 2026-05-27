import { useEffect, useState, type FormEvent } from "react";
import { User, LogOut, Lock, ChevronRight, Car, Plus, X, Trash2, Check } from "lucide-react";
import axios from "axios";
import ChangePasswordModal from "../components/ChangePasswordModal";
import Spinner from "../components/Spinner";
import {
  getVehicles,
  addVehicle,
  deleteVehicle,
  type VehicleResponseDTO,
} from "../services/userService";
import type { AuthUser } from "../routes/ProtectedRoute";

// ─── Mobile-optimised vehicles section ───────────────────────────────────────

function MobileVehiclesSection() {
  const [vehicles, setVehicles] = useState<VehicleResponseDTO[]>([]);
  const [loading, setLoading] = useState(true);
  const [adding, setAdding] = useState(false);
  const [plate, setPlate] = useState("");
  const [saving, setSaving] = useState(false);
  const [deletingId, setDeletingId] = useState<number | null>(null);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    getVehicles()
      .then(setVehicles)
      .catch((err) =>
        setError(err instanceof Error ? err.message : "Erro ao obter veículos.")
      )
      .finally(() => setLoading(false));
  }, []);

  function formatPlate(raw: string) {
    let value = raw.toUpperCase().replace(/[^A-Z0-9]/g, "").slice(0, 6);
    if (value.length > 4) value = `${value.slice(0, 2)}-${value.slice(2, 4)}-${value.slice(4)}`;
    else if (value.length > 2) value = `${value.slice(0, 2)}-${value.slice(2)}`;
    return value;
  }

  async function handleAdd(e: FormEvent) {
    e.preventDefault();
    setSaving(true);
    setError(null);
    try {
      const newVehicle = await addVehicle({ licensePlate: plate.trim() });
      setVehicles((prev) => [...prev, newVehicle]);
      setPlate("");
      setAdding(false);
    } catch (err: unknown) {
      if (axios.isAxiosError(err)) {
        setError(err.response?.data?.message ?? err.message ?? "Erro ao adicionar veículo.");
      } else {
        setError(err instanceof Error ? err.message : "Erro ao adicionar veículo.");
      }
    } finally {
      setSaving(false);
    }
  }

  async function handleDelete(id: number) {
    setDeletingId(id);
    try {
      setError(null);
      await deleteVehicle(id);
      setVehicles((prev) => prev.filter((v) => v.id !== id));
    } catch (err) {
      setError(err instanceof Error ? err.message : "Erro ao remover veículo.");
    } finally {
      setDeletingId(null);
    }
  }

  return (
    <div className="rounded-2xl border border-border bg-white overflow-hidden">
      {/* Header */}
      <div className="flex items-center justify-between px-4 py-3 border-b border-border">
        <div className="flex items-center gap-2">
          <Car size={16} className="text-primary" />
          <span className="text-sm font-semibold text-text">Os meus veículos</span>
        </div>
        <button
          type="button"
          onClick={() => { setAdding((v) => !v); setError(null); setPlate(""); }}
          className={`w-8 h-8 rounded-lg flex items-center justify-center transition ${
            adding ? "bg-gray-100 text-text-muted" : "bg-primary text-white"
          }`}
        >
          {adding ? <X size={16} /> : <Plus size={16} />}
        </button>
      </div>

      {/* Add form */}
      {adding && (
        <form onSubmit={handleAdd} className="px-4 py-3 border-b border-border flex flex-col gap-3 bg-gray-50">
          <div className="flex items-center gap-2 rounded-xl border border-border bg-white px-3 py-2.5 focus-within:border-primary">
            <Car size={16} className="text-text-muted shrink-0" />
            <input
              type="text"
              value={plate}
              onChange={(e) => setPlate(formatPlate(e.target.value))}
              placeholder="AB-12-CD"
              maxLength={8}
              pattern="[A-Z0-9]{2}-[A-Z0-9]{2}-[A-Z0-9]{2}"
              required
              autoFocus
              className="flex-1 bg-transparent text-base font-semibold text-text outline-none placeholder:text-text-subtle tracking-widest"
            />
          </div>
          {error && (
            <p className="text-xs font-semibold text-danger">{error}</p>
          )}
          <button
            type="submit"
            disabled={saving}
            className="flex items-center justify-center gap-2 rounded-xl bg-primary px-4 py-2.5 text-sm font-semibold text-white disabled:opacity-60"
          >
            <Check size={15} />
            {saving ? "A adicionar..." : "Adicionar"}
          </button>
        </form>
      )}

      {/* Vehicle list */}
      {loading ? (
        <div className="flex items-center gap-2 px-4 py-4 text-sm text-text-subtle">
          <Spinner size="sm" />
          A carregar...
        </div>
      ) : vehicles.length === 0 ? (
        <p className="px-4 py-4 text-sm text-text-muted">
          Sem veículos associados. Toque em + para adicionar.
        </p>
      ) : (
        <ul>
          {vehicles.map((vehicle, i) => (
            <li
              key={vehicle.id}
              className={`flex items-center justify-between px-4 py-3 ${
                i < vehicles.length - 1 ? "border-b border-border" : ""
              }`}
            >
              <div className="flex items-center gap-3">
                <div className="w-9 h-9 rounded-xl bg-primary-light flex items-center justify-center shrink-0">
                  <Car size={16} className="text-primary" />
                </div>
                <span className="text-base font-bold text-text tracking-widest">
                  {vehicle.licensePlate}
                </span>
              </div>
              <button
                type="button"
                onClick={() => void handleDelete(vehicle.id)}
                disabled={deletingId === vehicle.id}
                className="w-9 h-9 flex items-center justify-center rounded-xl text-danger hover:bg-danger-light disabled:opacity-40 transition"
              >
                <Trash2 size={16} />
              </button>
            </li>
          ))}
        </ul>
      )}
    </div>
  );
}

// ─── Account tab ─────────────────────────────────────────────────────────────

type MobileAccountTabProps = {
  user: AuthUser | null;
  onLogout?: () => void;
};

export default function MobileAccountTab({ user, onLogout }: MobileAccountTabProps) {
  const [isPasswordModalOpen, setIsPasswordModalOpen] = useState(false);
  const isClient = user?.authorities.includes("ROLE_CLIENT") ?? false;

  async function handlePasswordChanged() {
    onLogout?.();
  }

  return (
    <div className="flex flex-col gap-4 p-4 pb-8">
      {/* Avatar + info */}
      <div className="card flex flex-col items-center gap-3 py-6">
        <div className="w-16 h-16 rounded-full bg-primary flex items-center justify-center text-white shadow-sm">
          <User size={28} />
        </div>
        <div className="text-center">
          <p className="text-lg font-bold text-text">{user?.name ?? "—"}</p>
          <p className="text-sm text-text-muted mt-0.5">{user?.email ?? "—"}</p>
        </div>
      </div>

      {/* Password */}
      <button
        type="button"
        onClick={() => setIsPasswordModalOpen(true)}
        className="w-full flex items-center gap-3 px-4 py-3.5 rounded-2xl bg-white border border-border text-sm font-semibold text-text"
      >
        <div className="w-8 h-8 rounded-lg bg-primary-light flex items-center justify-center shrink-0">
          <Lock size={16} className="text-primary" />
        </div>
        Alterar password
        <ChevronRight size={16} className="ml-auto text-text-muted" />
      </button>

      {/* Vehicles — clients only */}
      {isClient && <MobileVehiclesSection />}

      {/* Logout */}
      <button
        type="button"
        onClick={onLogout}
        className="w-full flex items-center justify-center gap-2 px-4 py-3.5 rounded-2xl border border-danger-border bg-danger-light text-sm font-semibold text-danger"
      >
        <LogOut size={18} />
        Terminar sessão
      </button>

      <ChangePasswordModal
        isOpen={isPasswordModalOpen}
        onClose={() => setIsPasswordModalOpen(false)}
        onPasswordChanged={handlePasswordChanged}
      />
    </div>
  );
}
