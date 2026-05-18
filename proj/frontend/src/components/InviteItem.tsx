import { CalendarDays, Mail, Clock3 , XCircle} from "lucide-react";
import { useState } from "react";

import {
  cancelInvite,
  type InviteStatus,
  type SendInviteDTO,
} from "../services/invitationService";

type InviteItemProps = {
  invite: SendInviteDTO;
};

export default function InviteItem({
  invite,
}: InviteItemProps) {

  const [isCancelling, setIsCancelling] = useState(false);
  const [localStatus, setLocalStatus] = useState<InviteStatus>(invite.status);

  async function handleCancelInvite() {
    try {
      setIsCancelling(true);

      await cancelInvite(invite.id);

      setLocalStatus("CANCELLED");
    } finally {
      setIsCancelling(false);
    }
  }

  function formatDate(date: string) {
    return new Date(date).toLocaleDateString("pt-PT", {
      day: "2-digit",
      month: "2-digit",
      year: "numeric",
    });
  }

  function getStatusStyle(status: InviteStatus) {
    switch (status) {
      case "PENDING":
        return "bg-yellow-100 text-yellow-700";

      case "ACCEPTED":
        return "bg-emerald-100 text-emerald-700";

      case "EXPIRED":
        return "bg-red-100 text-red-700";
      
      case "CANCELLED":
        return "bg-gray-100 text-gray-700";

      default:
        return "bg-gray-100 text-gray-700";
    }
  }

  function getStatusLabel(status: InviteStatus) {
    switch (status) {
      case "PENDING":
        return "Pendente";

      case "ACCEPTED":
        return "Aceite";

      case "EXPIRED":
        return "Expirado";

      case "CANCELLED":
        return "Cancelado";

      default:
        return status;
    }
  }

  return (
    <div className="rounded-3xl border border-gray-200 bg-white p-6 shadow-sm">
      <div className="flex flex-col gap-6 lg:flex-row lg:items-start lg:justify-between">
        <div className="space-y-5">
          <div>
            <p className="mb-2 text-sm font-medium text-gray-500">
              Estado
            </p>

            <span
              className={`inline-flex rounded-full px-4 py-2 text-sm font-semibold ${getStatusStyle(
                localStatus
              )}`}
            >
              {getStatusLabel(localStatus)}
            </span>
          </div>

          <div className="flex items-center gap-3 text-gray-600">
            <Mail className="h-5 w-5 text-emerald-700" />

            <span className="font-medium">
              {invite.manager_email}
            </span>
          </div>
        </div>

        {localStatus === "PENDING" && (
          <button
            type="button"
            onClick={handleCancelInvite}
            disabled={isCancelling}
            className="inline-flex items-center gap-2 rounded-xl border border-red-200 bg-red-50 px-4 py-2 text-sm font-semibold text-red-600 transition hover:bg-red-100 disabled:cursor-not-allowed disabled:opacity-60"
          >
            <XCircle className="h-4 w-4" />
            {isCancelling ? "A cancelar..." : "Cancelar convite"}
          </button>
        )}

        <div className="grid grid-cols-1 gap-4 sm:grid-cols-2 lg:w-[420px]">
          <div className="rounded-2xl bg-gray-50 p-4">
            <div className="mb-2 flex items-center gap-2 text-gray-500">
              <CalendarDays className="h-4 w-4" />

              <span className="text-sm font-medium">
                Data de Criação
              </span>
            </div>

            <p className="text-lg font-semibold text-emerald-700">
              {formatDate(invite.creationDate)}
            </p>
          </div>

          <div className="rounded-2xl bg-gray-50 p-4">
            <div className="mb-2 flex items-center gap-2 text-gray-500">
              <Clock3 className="h-4 w-4" />

              <span className="text-sm font-medium">
                Expira em
              </span>
            </div>

            <p className="text-lg font-semibold text-emerald-700">
              {formatDate(invite.expireDate)}
            </p>
          </div>
        </div>
      </div>
    </div>
  );
}