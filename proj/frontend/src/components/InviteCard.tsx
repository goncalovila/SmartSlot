import { List, Mail, Plus } from "lucide-react";

type InviteCardProps = {
  onViewInvites: () => void;
  onSendInvite: () => void;
};

export default function InviteCard({
  onViewInvites,
  onSendInvite,
}: InviteCardProps) {
  return (
    <div className="w-full rounded-3xl border border-gray-200 bg-white p-8 shadow-sm">
      <div className="mb-8 flex items-center gap-4">
        <div className="flex h-14 w-14 items-center justify-center rounded-2xl bg-emerald-100">
          <Mail className="h-7 w-7 text-emerald-700" />
        </div>

        <div>
          <h2 className="text-3xl font-bold text-emerald-800">
            Convites
          </h2>
        </div>
      </div>

      <div className="flex flex-col gap-4 md:flex-row">
        <button
          onClick={onViewInvites}
          className="group flex flex-1 items-center justify-center gap-3 rounded-2xl border border-emerald-200 bg-emerald-50 px-6 py-5 transition-all duration-200 hover:-translate-y-0.5 hover:bg-emerald-100"
        >
          <div className="rounded-xl bg-white p-2 shadow-sm">
            <List className="h-5 w-5 text-emerald-700" />
          </div>

          <div className="text-left">
            <p className="font-semibold text-emerald-800">
              Ver Convites
            </p>
          </div>
        </button>

        <button
          onClick={onSendInvite}
          className="group flex flex-1 items-center justify-center gap-3 rounded-2xl bg-emerald-700 px-6 py-5 text-white shadow-md transition-all duration-200 hover:-translate-y-0.5 hover:bg-emerald-800"
        >
          <div className="rounded-xl bg-white/15 p-2">
            <Plus className="h-5 w-5" />
          </div>

          <div className="text-left">
            <p className="font-semibold">
              Enviar Convite
            </p>
          </div>
        </button>
      </div>
    </div>
  );
}