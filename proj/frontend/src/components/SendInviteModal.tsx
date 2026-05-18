import { useState } from "react";
import { Mail, Send, UserPlus, X } from "lucide-react";
import { createInvite } from "../services/invitationService";

type SendInviteModalProps = {
  isOpen: boolean;
  onClose: () => void;
};

export default function SendInviteModal({
  isOpen,
  onClose,
}: SendInviteModalProps) {
  const [email, setEmail] = useState("");
  const [isLoading, setIsLoading] = useState(false);
  const [successMessage, setSuccessMessage] = useState("");
  const [errorMessage, setErrorMessage] = useState("");

  if (!isOpen) return null;

  async function handleSubmit(e: React.FormEvent<HTMLFormElement>) {
    e.preventDefault();

    setIsLoading(true);
    setSuccessMessage("");
    setErrorMessage("");

    try {
      const message = await createInvite({ email });

      setSuccessMessage(message);
      setEmail("");
    } catch {
      setErrorMessage("Não foi possível enviar o convite.");
    } finally {
      setIsLoading(false);
    }
  }

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/40 px-4">
      <div className="w-full max-w-xl rounded-3xl bg-white p-8 shadow-2xl">
        <div className="mb-8 flex items-start justify-between">
          <div className="flex items-center gap-5">
            <div className="flex h-16 w-16 items-center justify-center rounded-full bg-emerald-700">
              <UserPlus className="h-8 w-8 text-white" />
            </div>

            <div>
              <h2 className="text-3xl font-bold text-emerald-800">
                Novo Convite
              </h2>

              <p className="mt-1 text-lg text-gray-500">
                Envie um convite por email
              </p>
            </div>
          </div>

          <button
            type="button"
            onClick={onClose}
            className="rounded-full p-2 text-gray-400 transition hover:bg-gray-100 hover:text-gray-700"
          >
            <X className="h-6 w-6" />
          </button>
        </div>

        <form onSubmit={handleSubmit}>
          <label className="mb-3 block text-lg font-semibold text-gray-700">
            Email do Gestor
          </label>

          <div className="mb-6 flex items-center gap-4 rounded-2xl border border-gray-300 px-5 py-4 focus-within:border-emerald-700">
            <Mail className="h-6 w-6 text-gray-400" />

            <input
              type="email"
              required
              value={email}
              onChange={(e) => setEmail(e.target.value)}
              placeholder="gestor@email.com"
              className="w-full text-lg outline-none placeholder:text-gray-400"
            />
          </div>

          {successMessage && (
            <p className="mb-4 rounded-xl bg-emerald-50 px-4 py-3 text-sm font-medium text-emerald-700">
              {successMessage}
            </p>
          )}

          {errorMessage && (
            <p className="mb-4 rounded-xl bg-red-50 px-4 py-3 text-sm font-medium text-red-700">
              {errorMessage}
            </p>
          )}

          <button
            type="submit"
            disabled={isLoading}
            className="flex w-full items-center justify-center gap-3 rounded-2xl bg-emerald-700 px-6 py-5 text-lg font-bold text-white transition hover:bg-emerald-800 disabled:cursor-not-allowed disabled:opacity-60"
          >
            <Send className="h-6 w-6" />
            {isLoading ? "A enviar..." : "Enviar Convite"}
          </button>
        </form>
      </div>
    </div>
  );
}