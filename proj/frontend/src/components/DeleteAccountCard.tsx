import { useState } from "react";
import { Trash2, AlertTriangle, X } from "lucide-react";
import { useNavigate } from "react-router-dom";

import { deleteUser } from "../services/userService";
import { logoutUser } from "../services/authService";

export default function DeleteAccountCard() {
  const [isModalOpen, setIsModalOpen] = useState(false);
  const [loading, setLoading] = useState(false);

  const navigate = useNavigate();

  async function handleDeleteAccount() {
    try {
      setLoading(true);

      await deleteUser();
      await logoutUser();

      navigate("/", {
        replace: true,
      });
    } finally {
      setLoading(false);
    }
  }

  return (
    <>
      <section className="rounded-2xl bg-white p-8 shadow-sm border border-border">
        <button
          type="button"
          onClick={() => setIsModalOpen(true)}
          className="flex items-center gap-3 rounded-xl bg-red-600 px-6 py-3 text-base font-bold text-white transition hover:bg-red-700"
        >
          <Trash2 size={20} />
          Eliminar Conta
        </button>
      </section>

      {isModalOpen && (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/45 px-4">
          <div className="w-full max-w-xl rounded-3xl bg-white p-8 shadow-2xl">
            <div className="mb-6 flex items-start justify-between">
              <div className="flex items-center gap-4">
                <div className="flex h-16 w-16 items-center justify-center rounded-full bg-red-600 text-white">
                  <AlertTriangle size={34} />
                </div>

                <div>
                  <h2 className="text-3xl font-bold text-red-600">
                    Confirmar Eliminação
                  </h2>

                  <p className="mt-1 text-lg text-gray-500">
                    Esta ação é permanente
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

            <div className="rounded-2xl border border-red-200 bg-red-50 p-5">
              <p className="text-base leading-relaxed text-red-700">
                Tem a certeza que pretende eliminar a sua conta?
                <br />
                Todos os dados associados serão removidos permanentemente.
              </p>
            </div>

            <div className="mt-8 flex justify-end gap-4">
              <button
                type="button"
                onClick={() => setIsModalOpen(false)}
                disabled={loading}
                className="rounded-xl border border-gray-300 px-6 py-3 font-semibold text-gray-700 transition hover:bg-gray-100 disabled:opacity-60"
              >
                Cancelar
              </button>

              <button
                type="button"
                onClick={handleDeleteAccount}
                disabled={loading}
                className="flex items-center gap-3 rounded-xl bg-red-600 px-6 py-3 font-bold text-white transition hover:bg-red-700 disabled:opacity-60"
              >
                <Trash2 size={20} />
                {loading ? "A eliminar..." : "Eliminar Conta"}
              </button>
            </div>
          </div>
        </div>
      )}
    </>
  );
}