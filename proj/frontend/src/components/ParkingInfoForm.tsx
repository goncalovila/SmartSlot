import { Building2, MapPin } from "lucide-react";
import { useEffect, useState } from "react";
import { type ParkingSection } from "./SectionConfig";
import FloorsConfig from "./FloorsConfig";
import { type Visibility } from "../services/invitationService";

export type SpotType =
  | "STANDARD"
  | "ELECTRIC"
  | "REDUCED_MOBILITY"
  | "MOTO";

export type SpotRange = {
  id: string;
  type: SpotType;
  start: number;
  end: number;
};

export type ParkingFloor = {
  floorNumber: number;
  sections: ParkingSection[];
};

export type ParkingData = {
  name: string;
  address: string;
  numberOfFloors: number;
  subscriptionValue: number;
  openTime: string;
  closureTime: string;
  visibility: Visibility,
  floors: ParkingFloor[];
};

type ParkingInfoFormProps = {
  onChange: (data: ParkingData | null) => void;
};

export default function ParkingInfoForm({ onChange }: ParkingInfoFormProps) {
  const [name, setName] = useState("");
  const [address, setAddress] = useState("");
  const [numberOfFloors, setNumberOfFloors] = useState<number>(0);
  const [floors, setFloors] = useState<ParkingFloor[]>([]);
  const [subscriptionValue, setSubscriptionValue] = useState<number>(0);
  const [openTime, setOpenTime] = useState("");
  const [closureTime, setClosureTime] = useState("");
  const [visibility, setVisibility] = useState<Visibility>("PUBLIC");

  useEffect(() => {
    if (
      name &&
      address &&
      numberOfFloors > 0 &&
      subscriptionValue >= 0 &&
      openTime &&
      closureTime
    ) {
      onChange({
        name,
        address,
        numberOfFloors,
        subscriptionValue,
        openTime: `${openTime}:00`,
        closureTime: `${closureTime}:00`,
        visibility,
        floors,
      });
    } else {
      onChange(null);
    }
  }, [
    name,
    address,
    numberOfFloors,
    subscriptionValue,
    openTime,
    closureTime,
    visibility,
    floors,
    onChange,
  ]);

  return (
    <div className="space-y-8">
      <section className="w-full rounded-2xl bg-gray-50 p-8">
        <h2 className="mb-8 text-2xl font-semibold text-emerald-700">
          Informações do Estacionamento
        </h2>

        <div className="space-y-6">
          <div>
            <label className="mb-3 block font-semibold text-slate-700">
              Nome do Estacionamento *
            </label>

            <div className="flex items-center rounded-xl border border-slate-300 bg-white px-4 focus-within:border-emerald-600">
              <Building2 className="mr-4 h-6 w-6 text-slate-400" />

              <input
                type="text"
                value={name}
                onChange={(event) => setName(event.target.value)}
                placeholder="Ex: Estacionamento Centro"
                className="h-14 w-full bg-transparent text-lg outline-none placeholder:text-gray-400"
                required
              />
            </div>
          </div>

          <div>
            <label className="mb-3 block font-semibold text-slate-700">
              Morada *
            </label>

            <div className="flex items-center rounded-xl border border-slate-300 bg-white px-4 focus-within:border-emerald-600">
              <MapPin className="mr-4 h-6 w-6 text-slate-400" />

              <input
                type="text"
                value={address}
                onChange={(event) => setAddress(event.target.value)}
                placeholder="Ex: Rua Principal, 123, Lisboa"
                className="h-14 w-full bg-transparent text-lg outline-none placeholder:text-gray-400"
                required
              />
            </div>
          </div>
                    
          <div>
            <label className="mb-3 block font-semibold text-slate-700">
              Visibilidade *
            </label>

            <select
              value={visibility}
              onChange={(event) => setVisibility(event.target.value as Visibility)}
              className="h-14 w-full rounded-xl border border-slate-300 bg-white px-6 text-lg outline-none focus:border-emerald-600 md:w-1/2"
              required
            >
              <option value="PUBLIC">Público</option>
              <option value="PRIVATE">Privado</option>
            </select>
          </div>
          
          <div className="grid grid-cols-1 gap-6 md:grid-cols-2">
            <div>
              <label className="mb-3 block font-semibold text-slate-700">
                Hora de Abertura *
              </label>

              <input
                type="time"
                value={openTime}
                onChange={(event) => setOpenTime(event.target.value)}
                className="h-14 w-full rounded-xl border border-slate-300 bg-white px-6 text-lg outline-none focus:border-emerald-600"
                required
              />
            </div>

            <div>
              <label className="mb-3 block font-semibold text-slate-700">
                Hora de Fecho *
              </label>

              <input
                type="time"
                value={closureTime}
                onChange={(event) => setClosureTime(event.target.value)}
                className="h-14 w-full rounded-xl border border-slate-300 bg-white px-6 text-lg outline-none focus:border-emerald-600"
                required
              />
            </div>
          </div>

          <div>
            <label className="mb-3 block font-semibold text-slate-700">
              Número de Pisos *
            </label>

            <input
              type="number"
              min={1}
              step={1}
              value={numberOfFloors || ""}
              onChange={(event) => {
                const value = Number(event.target.value);

                if (Number.isInteger(value) && value >= 0) {
                  setNumberOfFloors(value);
                }
              }}
              placeholder="Ex: 3"
              className="h-14 w-full rounded-xl border border-slate-300 bg-white px-6 text-lg outline-none placeholder:text-gray-400 focus:border-emerald-600 md:w-1/2"
              required
            />
          </div>
          <div>
            <label className="mb-3 block font-semibold text-slate-700">
              Valor da Subscrição
            </label>

            <input
              type="number"
              min={0}
              step={0.01}
              value={subscriptionValue || ""}
              onChange={(event) => {
                const value = Number(event.target.value);

                if (value >= 0) {
                  setSubscriptionValue(value);
                }
              }}
              placeholder="Ex: 25.00"
              className="h-14 w-full rounded-xl border border-slate-300 bg-white px-6 text-lg outline-none placeholder:text-gray-400 focus:border-emerald-600 md:w-1/2"
            />
          </div>
        </div>
      </section>
      <FloorsConfig
        numberOfFloors={numberOfFloors}
        subscriptionValue={subscriptionValue}
        onChange={setFloors}
      />
    </div>
  );
}