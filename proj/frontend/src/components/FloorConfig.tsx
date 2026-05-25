import { Plus } from "lucide-react";
import type { ParkingFloor } from "./ParkingInfoForm";
import { type ParkingSection } from "./SectionConfig";
import SectionConfig from "./SectionConfig";

type ParkingFloorConfigProps = {
  floor: ParkingFloor;
  subscriptionValue: number;
  onChange: (updatedFloor: ParkingFloor) => void;
};

export default function FloorConfig({
  floor,
  subscriptionValue,
  onChange,
}: ParkingFloorConfigProps) {
  const addSection = () => {
    const newSection: ParkingSection = {
      id: crypto.randomUUID(),
      name: "",
      startSpot: 0,
      endSpot: 0,
      spotRanges: [],
      reservableRanges: [],
    };

    onChange({
      ...floor,
      sections: [...floor.sections, newSection],
    });
  };

  const updateSection = (updatedSection: ParkingSection) => {
    onChange({
      ...floor,
      sections: floor.sections.map((section) =>
        section.id === updatedSection.id ? updatedSection : section
      ),
    });
  };

  const removeSection = (sectionId: string) => {
    onChange({
      ...floor,
      sections: floor.sections.filter((section) => section.id !== sectionId),
    });
  };

  return (
    <div className="rounded-2xl border border-slate-200 bg-white p-6">
    <div className="mb-5">
      <label className="block">
        <span className="mb-2 block text-xl font-bold text-slate-900">
          Nome do piso
        </span>

        <div className="flex items-center gap-2">
          <span className="text-lg font-semibold text-slate-600">
            Piso
          </span>

          <input
            type="text"
            value={floor.name}
            onChange={(event) =>
              onChange({
                ...floor,
                name: event.target.value,
              })
            }
            placeholder="Ex: 1, -1, 0"
            className="h-12 w-full rounded-xl border border-slate-300 px-4 text-lg font-semibold outline-none focus:border-emerald-700"
          />
        </div>
      </label>
    </div>

      <div className="space-y-5">
        {floor.sections.map((section) => (
          <SectionConfig
            key={section.id}
            section={section}
            subscriptionValue={subscriptionValue}
            onChange={updateSection}
            onRemove={() => removeSection(section.id)}
          />
        ))}

        <button
          type="button"
          onClick={addSection}
          className="flex h-12 w-full items-center justify-center gap-2 rounded-xl border border-dashed border-emerald-700 font-semibold text-emerald-700 hover:bg-emerald-50"
        >
          <Plus className="h-5 w-5" />
          Adicionar Secção
        </button>
      </div>
    </div>
  );
}