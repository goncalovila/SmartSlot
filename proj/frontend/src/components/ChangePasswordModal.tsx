import { useState } from "react";
import { Lock, X, KeyRound, Check } from "lucide-react";

import {
  updateUserPassword,
  type UpdateUserPasswordDTO,
} from "../services/userService";

type ChangePasswordModalProps = {
  isOpen: boolean;
  onClose: () => void;
  onPasswordChanged: () => Promise<void>;
};

export default function ChangePasswordModal({
  isOpen,
  onClose,
  onPasswordChanged,
}: ChangePasswordModalProps) {
  const [errorMessage, setErrorMessage] = useState("");
  const [passwordData, setPasswordData] =
    useState<UpdateUserPasswordDTO>({
      oldPassword: "",
      newPassword: "",
    });
  const [loading, setLoading] = useState(false);

  if (!isOpen) return null;

  async function handleSubmit(e: React.FormEvent) {
    e.preventDefault();

    try {
      setLoading(true);
      setErrorMessage("");

      await updateUserPassword(passwordData);

      setPasswordData({
        oldPassword: "",
        newPassword: "",
      });

      onClose();
      await onPasswordChanged();
    } catch (error: any) {
      setErrorMessage(
        error?.response?.data?.message ||
        error?.message ||
        "Erro ao alterar password."
      );
    } finally {
      setLoading(false);
    }
  }

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/45">
      <div className="w-full max-w-xl rounded-3xl bg-white p-8 shadow-2xl">
        <div className="mb-7 flex items-start justify-between">
          <div className="flex items-center gap-4">
            <div className="flex h-16 w-16 items-center justify-center rounded-full bg-emerald-700 text-white">
              <Lock size={32} />
            </div>

            <div>
              <h2 className="text-3xl font-bold text-emerald-700">
                Alterar Password
              </h2>
              <p className="mt-1 text-lg text-gray-500">
                Atualize a password da sua conta
              </p>
            </div>
          </div>

          <button
            type="button"
            onClick={onClose}
            className="text-gray-400 transition hover:text-gray-700"
          >
            <X size={26} />
          </button>
        </div>

        <form onSubmit={handleSubmit} className="space-y-5">
          <div>
            <label className="mb-2 block text-lg font-semibold text-gray-700">
              Password atual
            </label>

            <div className="flex items-center gap-3 rounded-2xl border border-gray-300 px-4 py-4 focus-within:border-emerald-700">
              <KeyRound size={22} className="text-gray-400" />

              <input
                type="password"
                value={passwordData.oldPassword}
                onChange={(e) =>
                setPasswordData((prev) => ({
                    ...prev,
                    oldPassword: e.target.value,
                }))
                }
                placeholder="Introduza a password atual"
                className="w-full bg-transparent text-lg font-semibold text-gray-900 outline-none placeholder:text-gray-400"
                required
              />
            </div>
          </div>

          <div>
            <label className="mb-2 block text-lg font-semibold text-gray-700">
              Nova password
            </label>

            <div className="flex items-center gap-3 rounded-2xl border border-gray-300 px-4 py-4 focus-within:border-emerald-700">
              <Lock size={22} className="text-gray-400" />

              <input
                type="password"
                value={passwordData.newPassword}
                onChange={(e) =>
                setPasswordData((prev) => ({
                    ...prev,
                    newPassword: e.target.value,
                }))
                }
                placeholder="Introduza a nova password"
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
            disabled={loading}
            className="mt-4 flex w-full items-center justify-center gap-3 rounded-2xl bg-emerald-700 px-6 py-4 text-lg font-bold text-white transition hover:bg-emerald-800 disabled:opacity-60"
          >
            <Check size={22} />
            {loading ? "A alterar..." : "Alterar Password"}
          </button>
        </form>
      </div>
    </div>
  );
}