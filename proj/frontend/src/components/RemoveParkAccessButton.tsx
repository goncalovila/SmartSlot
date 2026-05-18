import { useState } from "react";
import { LogOut } from "lucide-react";
import { removeMyAccess } from "../services/parkManagementService";

type RemoveParkAccessButtonProps = {
  parkId: number;
  parkName: string;
  onSuccess?: () => void;
};

export default function RemoveParkAccessButton({
  parkId,
  parkName,
  onSuccess,
}: RemoveParkAccessButtonProps) {
  const [isLoading, setIsLoading] = useState(false);
  const [showConfirm, setShowConfirm] = useState(false);

  async function handleRemove() {
    setIsLoading(true);
    try {
      await removeMyAccess(parkId);
      onSuccess?.();
      setShowConfirm(false);
    } catch {
      alert("Erro ao remover acesso.");
    } finally {
      setIsLoading(false);
    }
  }

  if (showConfirm) {
    return (
      <div className="rounded-xl bg-red-50 p-4 border border-red-200">
        <p className="text-sm text-red-700 mb-3">
          Tem certeza que deseja remover o seu acesso ao parque "{parkName}"?
        </p>
        <div className="flex gap-3">
          <button
            onClick={handleRemove}
            disabled={isLoading}
            className="rounded-lg bg-red-600 px-4 py-2 text-sm font-semibold text-white hover:bg-red-700"
          >
            {isLoading ? "A remover..." : "Sim, remover acesso"}
          </button>
          <button
            onClick={() => setShowConfirm(false)}
            className="rounded-lg bg-gray-200 px-4 py-2 text-sm font-semibold text-gray-700 hover:bg-gray-300"
          >
            Cancelar
          </button>
        </div>
      </div>
    );
  }

  return (
    <button
      onClick={() => setShowConfirm(true)}
      className="flex items-center gap-2 rounded-lg bg-red-50 px-4 py-2 text-sm font-medium text-red-600 transition hover:bg-red-100"
    >
      <LogOut className="h-4 w-4" />
      Remover meu acesso
    </button>
  );
}
