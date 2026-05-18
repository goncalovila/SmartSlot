import { KeyRound } from "lucide-react";
import { useState } from "react";
import { useNavigate } from "react-router-dom";

import ManagerAccountForm, {
  type ManagerAccountData,
} from "./ManagerAccountForm";

import ParkingInfoForm, {
  type ParkingData,
} from "./ParkingInfoForm";

type CreateManagerParkingData = {
  manager: ManagerAccountData;
  parking: ParkingData;
};

type CreateManagerParkingFormProps = {
  onSubmit: (data: CreateManagerParkingData) => Promise<void>;
  error?: string | null;
};

function areAllFloorsConfigured(parkingData: ParkingData | null) {
  if (!parkingData) return false;

  return parkingData.floors.every((floor) =>
    floor.sections.some(
      (section) =>
        section.name.trim() !== "" &&
        section.startSpot < section.endSpot
    )
  );
}

export default function CreateManagerParkForm({
  onSubmit,
  error
}: CreateManagerParkingFormProps) {
  const navigate = useNavigate();
  const [managerData, setManagerData] =
    useState<ManagerAccountData | null>(null);

  const [parkingData, setParkingData] =
    useState<ParkingData | null>(null);

  const canSubmit = managerData !== null && parkingData !== null && areAllFloorsConfigured(parkingData);

  const handleSubmit = (event: React.FormEvent<HTMLFormElement>) => {
    event.preventDefault();

    if (!managerData || !parkingData) return;

    onSubmit({
      manager: managerData,
      parking: parkingData,
    });
  };

  return (
    <form
      onSubmit={handleSubmit}
      className="mx-auto w-full max-w-5xl rounded-3xl bg-white p-8 shadow-lg"
    >
      <div className="mb-10 text-center">
        <div className="mx-auto mb-5 flex h-16 w-16 items-center justify-center rounded-full bg-emerald-700 text-white">
          <KeyRound className="h-8 w-8" />
        </div>

        <h1 className="text-3xl font-bold text-emerald-700">
          Criar Conta de Gestor
        </h1>

        <p className="mt-2 text-lg text-slate-600">
          Preencha os seus dados e as informações do estacionamento
        </p>
      </div>

      <div className="space-y-8">
        <ManagerAccountForm onChange={setManagerData} />

        <ParkingInfoForm onChange={setParkingData} />
      </div>

      {error && (
        <div className="mt-6 rounded-xl border border-red-300 bg-red-50 px-4 py-3 text-red-700">
          {error}
        </div>
      )}

      <div className="mt-10 grid grid-cols-1 gap-5 md:grid-cols-2">
        <button
          type="button"
          onClick={() => navigate("/")}
          className="h-14 rounded-xl border border-slate-300 font-semibold text-slate-700 hover:bg-slate-50"
        >
          Cancelar
        </button>

        <button
          type="submit"
          disabled={!canSubmit}
          className="h-14 rounded-xl bg-emerald-700 font-semibold text-white hover:bg-emerald-800 disabled:cursor-not-allowed disabled:opacity-50"
        >
          Criar Conta
        </button>
      </div>
    </form>
  );
}