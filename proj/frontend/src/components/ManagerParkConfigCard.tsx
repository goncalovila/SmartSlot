import { useEffect, useMemo, useState, type ReactNode } from "react";
import {
  Accessibility,
  Bike,
  Building2,
  Check,
  ChevronDown,
  ChevronUp,
  Clock,
  Layers,
  MapPin,
  Pencil,
  Plus,
  SquareParking,
  Trash2,
  Users,
  X,
  Zap,
  Eye
} from "lucide-react";
import type {
  FloorFullInfoDTO,
  ParkFullInfoDTO,
  SectionFullInfoDTO,
  SpotType,
} from "../types/subscription.ts";
import {
  addFloor,
  addSection,
  addSpotsToSection,
  deleteFloor,
  deleteSection,
  getManagerPark,
  updateFloor,
  updateManagerPark,
  updateSection,
  type CreateParkingSpotDTO,
  type UpdateParkDTO,
} from "../services/parkManagementService.ts";
import type { Visibility } from "../services/invitationService.ts";

type ParkForm = UpdateParkDTO;

type NamedEdit = {
  id: number;
  name: string;
};

type SpotRangeDraft = {
  id: string;
  type: SpotType;
  start: number;
  end: number;
};

type ReservableRangeDraft = {
  id: string;
  start: number;
  end: number;
};

type SpotBatchDraft = {
  prefix: string;
  startSpot: number;
  endSpot: number;
  spotRanges: SpotRangeDraft[];
  reservableRanges: ReservableRangeDraft[];
};

type SectionDraft = SpotBatchDraft & {
  name: string;
};

type FloorDraft = {
  name: string;
  section: SectionDraft;
};

const spotTypeLabels: Record<SpotType, string> = {
  STANDARD: "Normal",
  ELECTRIC: "Elétrico",
  REDUCED_MOBILITY: "Mobilidade reduzida",
  MOTO: "Mota",
};

const specialSpotTypeLabels: Record<Exclude<SpotType, "STANDARD">, string> = {
  ELECTRIC: "Elétrico",
  REDUCED_MOBILITY: "Mobilidade reduzida",
  MOTO: "Mota",
};

function makeId() {
  return crypto.randomUUID();
}

function toTimeInput(value: string) {
  return value.slice(0, 5);
}

function toApiTime(value: string) {
  return value.length === 5 ? `${value}:00` : value;
}

function emptySpotDraft(section: Pick<SectionFullInfoDTO, "name" | "numSpots">): SpotBatchDraft {
  const nextSpot = section.numSpots + 1;

  return {
    prefix: `${section.name}-`,
    startSpot: nextSpot,
    endSpot: nextSpot,
    spotRanges: [],
    reservableRanges: [],
  };
}

function emptySectionDraft(name: string, prefix: string, startSpot = 1): SectionDraft {
  return {
    name,
    prefix,
    startSpot,
    endSpot: startSpot,
    spotRanges: [],
    reservableRanges: [],
  };
}

function nextSectionLetter(index: number) {
  return String.fromCharCode(65 + (index % 26));
}

function emptyFloorDraft(park: ParkFullInfoDTO | null): FloorDraft {
  const floorNumber = (park?.floors.length ?? 0) + 1;

  return {
    name: `Piso ${floorNumber}`,
    section: emptySectionDraft("Setor A", "A-", 1),
  };
}

function emptySectionDraftForFloor(floor: FloorFullInfoDTO): SectionDraft {
  const letter = nextSectionLetter(floor.sections.length);

  return emptySectionDraft(`Setor ${letter}`, `${letter}-`, 1);
}

function buildParkForm(park: ParkFullInfoDTO): ParkForm {
  return {
    name: park.name,
    address: park.address,
    openTime: toTimeInput(park.openTime),
    closureTime: toTimeInput(park.closureTime),
    subscriptionValue: park.subscriptionValue,
    visibility: park.visibility
  };
}

function countTotalSpots(park: ParkFullInfoDTO | null) {
  if (!park) return 0;

  return park.floors.reduce(
    (floorTotal, floor) => floorTotal + floor.numSpots,
    0
  );
}

function countBookableSpots(park: ParkFullInfoDTO | null) {
  if (!park) return 0;

  return park.floors.reduce(
    (floorTotal, floor) =>
      floorTotal +
      floor.sections.reduce(
        (sectionTotal, section) =>
          sectionTotal + (section.spotsPerTypeAndBookable.BOOKABLE ?? 0),
        0
      ),
    0
  );
}

function formatSpotSummary(section: SectionFullInfoDTO) {
  const entries = Object.entries(section.spotsPerTypeAndBookable).filter(
    (entry): entry is [SpotType, number] =>
      entry[0] !== "BOOKABLE" && entry[0] in spotTypeLabels && entry[1] > 0
  );

  if (entries.length === 0) return "Sem lugares configurados";

  return entries
    .map(([type, count]) => `${spotTypeLabels[type]}: ${count}`)
    .join(" · ");
}

function rangesOverlap(
  aStart: number,
  aEnd: number,
  bStart: number,
  bEnd: number
) {
  return aStart <= bEnd && bStart <= aEnd;
}

function buildSpots(draft: SpotBatchDraft): CreateParkingSpotDTO[] {
  return Array.from({ length: draft.endSpot - draft.startSpot + 1 }, (_, index) => {
    const number = draft.startSpot + index;
    const specialRange = draft.spotRanges.find((range) =>
      number >= range.start && number <= range.end
    );
    const isBookable = draft.reservableRanges.some((range) =>
      number >= range.start && number <= range.end
    );

    return {
      name: `${draft.prefix}${String(number).padStart(2, "0")}`,
      type: specialRange?.type ?? "STANDARD",
      bookable: isBookable,
    };
  });
}

function isValidSpotDraft(draft: SpotBatchDraft): boolean {
  return draft.prefix.trim().length > 0 && draft.endSpot >= draft.startSpot;
}

function isValidSectionDraft(draft: SectionDraft): boolean {
  return draft.name.trim().length > 0 && isValidSpotDraft(draft);
}

function normalizeName(name: string) {
  return name.trim().toLowerCase();
}

function parkHasFloorName(
  park: ParkFullInfoDTO,
  name: string,
  ignoredFloorId?: number
) {
  const normalizedName = normalizeName(name);

  return park.floors.some(
    (floor) =>
      floor.id !== ignoredFloorId && normalizeName(floor.name) === normalizedName
  );
}

function floorHasSectionName(
  floor: FloorFullInfoDTO,
  name: string,
  ignoredSectionId?: number
) {
  const normalizedName = normalizeName(name);

  return floor.sections.some(
    (section) =>
      section.id !== ignoredSectionId &&
      normalizeName(section.name) === normalizedName
  );
}

export default function ManagerParkConfigCard() {
  const [park, setPark] = useState<ParkFullInfoDTO | null>(null);
  const [parkForm, setParkForm] = useState<ParkForm | null>(null);
  const [editingPark, setEditingPark] = useState(false);
  const [floorDraft, setFloorDraft] = useState<FloorDraft>(() =>
    emptyFloorDraft(null)
  );
  const [sectionDrafts, setSectionDrafts] = useState<Record<number, SectionDraft>>({});
  const [spotDrafts, setSpotDrafts] = useState<Record<number, SpotBatchDraft>>({});
  const [editingFloor, setEditingFloor] = useState<NamedEdit | null>(null);
  const [editingSection, setEditingSection] = useState<NamedEdit | null>(null);
  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [success, setSuccess] = useState<string | null>(null);

  const totalSpots = useMemo(() => countTotalSpots(park), [park]);
  const bookableSpots = useMemo(() => countBookableSpots(park), [park]);

  async function loadPark() {
    try {
      setLoading(true);
      setError(null);

      const data = await getManagerPark();
      setPark(data);
      setParkForm(buildParkForm(data));
      setFloorDraft(emptyFloorDraft(data));
    } catch (loadError) {
      setError(
        loadError instanceof Error
          ? loadError.message
          : "Não foi possível carregar o parque."
      );
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    void loadPark();
  }, []);

  function updateParkForm(data: Partial<ParkForm>) {
    setParkForm((current) => (current ? { ...current, ...data } : current));
  }

  async function handleSavePark() {
    if (!parkForm) return;

    try {
      setSaving(true);
      setError(null);
      setSuccess(null);

      const updatedPark = await updateManagerPark({
        ...parkForm,
        openTime: parkForm.openTime
          ? toApiTime(parkForm.openTime)
          : undefined,

        closureTime: parkForm.closureTime
          ? toApiTime(parkForm.closureTime)
          : undefined,
      });

      window.dispatchEvent(
        new CustomEvent("authChanged", {
          detail: {
            park: {
              id: updatedPark.id,
              name: updatedPark.name,
              visibility: updatedPark.visibility,
            },
          },
        })
      );

      setEditingPark(false);
      setSuccess("Informações do parque atualizadas.");
      await loadPark();
    } catch (saveError) {
      setError(
        saveError instanceof Error
          ? saveError.message
          : "Não foi possível guardar as alterações."
      );
    } finally {
      setSaving(false);
    }
  }

  async function handleAddFloor() {
    if (!park) return;

    const name = floorDraft.name.trim();
    const section = {
      ...floorDraft.section,
      name: floorDraft.section.name.trim(),
      prefix: floorDraft.section.prefix.trim(),
    };

    if (!name || !isValidSectionDraft(section)) {
      setError("O novo piso precisa de uma secção com pelo menos um lugar.");
      return;
    }

    if (parkHasFloorName(park, name)) {
      setError("Já existe um piso com esse nome neste parque.");
      return;
    }

    try {
      setSaving(true);
      setError(null);
      setSuccess(null);

      await addFloor({
        name,
        sections: [
          {
            name: section.name,
            spots: buildSpots(section),
          },
        ],
      });
      setSuccess("Piso adicionado.");
      await loadPark();
    } catch (floorError) {
      setError(
        floorError instanceof Error
          ? floorError.message
          : "Não foi possível adicionar o piso."
      );
    } finally {
      setSaving(false);
    }
  }

  async function handleUpdateFloor() {
    if (!park || !editingFloor || !editingFloor.name.trim()) return;

    const name = editingFloor.name.trim();

    if (parkHasFloorName(park, name, editingFloor.id)) {
      setError("Já existe um piso com esse nome neste parque.");
      return;
    }

    try {
      setSaving(true);
      setError(null);
      setSuccess(null);

      await updateFloor(editingFloor.id, { name });
      setEditingFloor(null);
      setSuccess("Piso atualizado.");
      await loadPark();
    } catch (floorError) {
      setError(
        floorError instanceof Error
          ? floorError.message
          : "Não foi possível atualizar o piso."
      );
    } finally {
      setSaving(false);
    }
  }

  async function handleDeleteFloor(floorId: number) {
    try {
      setSaving(true);
      setError(null);
      setSuccess(null);

      await deleteFloor(floorId);
      setSuccess("Piso removido.");
      await loadPark();
    } catch (floorError) {
      setError(
        floorError instanceof Error
          ? floorError.message
          : "Não foi possível remover o piso."
      );
    } finally {
      setSaving(false);
    }
  }

  async function handleAddSection(floorId: number) {
    if (!park) return;

    const floor = park.floors.find((currentFloor) => currentFloor.id === floorId);
    if (!floor) return;

    const draft = sectionDrafts[floorId] ?? emptySectionDraftForFloor(floor);
    const section = {
      ...draft,
      name: draft.name.trim(),
      prefix: draft.prefix.trim(),
    };

    if (!isValidSectionDraft(section)) {
      setError("A nova secção precisa de ter pelo menos um lugar.");
      return;
    }

    if (floorHasSectionName(floor, section.name)) {
      setError("Já existe uma secção com esse nome neste piso.");
      return;
    }

    try {
      setSaving(true);
      setError(null);
      setSuccess(null);

      await addSection(floorId, { name: section.name, spots: buildSpots(section) });
      setSectionDrafts((current) => {
        const next = { ...current };
        delete next[floorId];
        return next;
      });
      setSuccess("Secção adicionada.");
      await loadPark();
    } catch (sectionError) {
      setError(
        sectionError instanceof Error
          ? sectionError.message
          : "Não foi possível adicionar a secção."
      );
    } finally {
      setSaving(false);
    }
  }

  async function handleUpdateSection() {
    if (!park || !editingSection || !editingSection.name.trim()) return;

    const name = editingSection.name.trim();
    const floor = park.floors.find((currentFloor) =>
      currentFloor.sections.some((section) => section.id === editingSection.id)
    );

    if (!floor) return;

    if (floorHasSectionName(floor, name, editingSection.id)) {
      setError("Já existe uma secção com esse nome neste piso.");
      return;
    }

    try {
      setSaving(true);
      setError(null);
      setSuccess(null);

      await updateSection(editingSection.id, {
        name,
      });
      setEditingSection(null);
      setSuccess("Secção atualizada.");
      await loadPark();
    } catch (sectionError) {
      setError(
        sectionError instanceof Error
          ? sectionError.message
          : "Não foi possível atualizar a secção."
      );
    } finally {
      setSaving(false);
    }
  }

  async function handleDeleteSection(sectionId: number) {
    try {
      setSaving(true);
      setError(null);
      setSuccess(null);

      await deleteSection(sectionId);
      setSuccess("Secção removida.");
      await loadPark();
    } catch (sectionError) {
      setError(
        sectionError instanceof Error
          ? sectionError.message
          : "Não foi possível remover a secção."
      );
    } finally {
      setSaving(false);
    }
  }

  async function handleAddSpots(section: SectionFullInfoDTO) {
    const draft = spotDrafts[section.id] ?? emptySpotDraft(section);
    const spotDraft = {
      ...draft,
      prefix: draft.prefix.trim(),
    };

    if (!isValidSpotDraft(spotDraft)) {
      setError("Indique um prefixo e um intervalo válido de lugares.");
      return;
    }

    try {
      setSaving(true);
      setError(null);
      setSuccess(null);

      await addSpotsToSection(section.id, buildSpots(spotDraft));
      setSpotDrafts((current) => ({
        ...current,
        [section.id]: {
          ...spotDraft,
          startSpot: spotDraft.endSpot + 1,
          endSpot: spotDraft.endSpot + 1,
          spotRanges: [],
          reservableRanges: [],
        },
      }));
      setSuccess("Lugares adicionados.");
      await loadPark();
    } catch (spotError) {
      setError(
        spotError instanceof Error
          ? spotError.message
          : "Não foi possível adicionar lugares."
      );
    } finally {
      setSaving(false);
    }
  }

  function setSpotDraft(section: SectionFullInfoDTO, data: Partial<SpotBatchDraft>) {
    setSpotDrafts((current) => ({
      ...current,
      [section.id]: {
        ...(current[section.id] ?? emptySpotDraft(section)),
        ...data,
      },
    }));
  }

  if (loading) {
    return (
      <section className="rounded-2xl bg-white p-8 shadow-sm">
        <p className="font-semibold text-gray-500">
          A carregar informação do parque...
        </p>
      </section>
    );
  }

  if (!park || !parkForm) {
    return (
      <section className="rounded-2xl bg-white p-8 shadow-sm">
        <p className="font-semibold text-red-500">
          Não foi possível carregar o parque.
        </p>
      </section>
    );
  }

  return (
    <section className="rounded-2xl bg-white p-8 shadow-sm">
      <div className="mb-8 flex flex-wrap items-center justify-between gap-4">
        <div className="flex items-center gap-3">
          <Building2 className="h-7 w-7 text-emerald-700" />
          <h2 className="text-2xl font-bold text-emerald-700">
            Informações do Estacionamento
          </h2>
        </div>

        {editingPark ? (
          <div className="flex gap-2">
            <button
              type="button"
              disabled={saving}
              onClick={() => {
                setParkForm(buildParkForm(park));
                setEditingPark(false);
              }}
              className="rounded-xl bg-gray-100 p-3 text-gray-600 hover:bg-gray-200 disabled:opacity-50"
            >
              <X className="h-5 w-5" />
            </button>
            <button
              type="button"
              disabled={saving}
              onClick={() => void handleSavePark()}
              className="rounded-xl bg-emerald-700 p-3 text-white hover:bg-emerald-800 disabled:opacity-50"
            >
              <Check className="h-5 w-5" />
            </button>
          </div>
        ) : (
          <button
            type="button"
            onClick={() => setEditingPark(true)}
            className="flex items-center gap-2 rounded-xl border border-emerald-700 px-4 py-2 font-semibold text-emerald-700 hover:bg-emerald-50"
          >
            <Pencil className="h-4 w-4" />
            Editar dados
          </button>
        )}
      </div>

      {error && (
        <div className="mb-5 rounded-xl border border-red-200 bg-red-50 px-4 py-3 text-sm font-semibold text-red-600">
          {error}
        </div>
      )}

      {success && (
        <div className="mb-5 rounded-xl border border-emerald-200 bg-emerald-50 px-4 py-3 text-sm font-semibold text-emerald-700">
          {success}
        </div>
      )}

      <div className="grid grid-cols-1 gap-8 lg:grid-cols-2">
        <EditableParkField
          label="Nome do Estacionamento"
          icon={<Building2 className="h-5 w-5 text-gray-400" />}
          value={parkForm.name ?? ""}
          editing={editingPark}
          onChange={(value) => updateParkForm({ name: value })}
        />

        <EditableParkField
          label="Morada"
          icon={<MapPin className="h-5 w-5 text-gray-400" />}
          value={parkForm.address ?? ""}
          editing={editingPark}
          onChange={(value) => updateParkForm({ address: value })}
        />

        <EditableParkField
          label="Abertura"
          icon={<Clock className="h-5 w-5 text-gray-400" />}
          value={parkForm.openTime ?? ""}
          type="time"
          editing={editingPark}
          onChange={(value) => updateParkForm({ openTime: value })}
        />

        <EditableParkField
          label="Encerramento"
          icon={<Clock className="h-5 w-5 text-gray-400" />}
          value={parkForm.closureTime ?? ""}
          type="time"
          editing={editingPark}
          onChange={(value) => updateParkForm({ closureTime: value })}
        />

        <EditableParkField
          label="Visibilidade"
          icon={<Eye className="h-5 w-5 text-gray-400" />}
          value={parkForm.visibility ?? ""}
          type="select"
          editing={editingPark}
          onChange={(value) => updateParkForm({ visibility: value as Visibility })}
          options={[
            { label: "Público", value: "PUBLIC" },
            { label: "Privado", value: "PRIVATE" },
          ]}
        />
      </div>

      <div className="mt-8 grid grid-cols-1 gap-4 md:grid-cols-3">
        <MetricCard label="Número de pisos" value={`${park.floors.length}`} />
        <MetricCard label="Total de lugares" value={`${totalSpots}`} />
        <MetricCard label="Lugares reserváveis" value={`${bookableSpots}`} />
      </div>

      <div className="mt-8">
        <label className="mb-2 block font-semibold text-gray-500">
          Valor mensal de subscrição
        </label>
        {editingPark ? (
          <input
            type="number"
            min={0}
            step={0.01}
            value={parkForm.subscriptionValue ?? ""}
            onChange={(event) =>
              updateParkForm({
                subscriptionValue:
                  event.target.value === "" ? null : Number(event.target.value),
              })
            }
            placeholder="Sem valor definido"
            className="h-12 w-full rounded-xl border border-gray-300 px-4 font-semibold outline-none focus:border-emerald-700 md:w-64"
          />
        ) : (
          <p className="text-xl font-bold text-gray-900">
            {park.subscriptionValue === null
              ? "Sem valor definido"
              : `${park.subscriptionValue.toFixed(2)} €`}
          </p>
        )}
      </div>

      <div className="mt-10 border-t border-gray-100 pt-8">
        <div className="mb-5 flex flex-wrap items-center justify-between gap-4">
          <div className="flex items-center gap-3">
            <Layers className="h-6 w-6 text-emerald-700" />
            <h3 className="text-xl font-bold text-emerald-700">
              Configuração de Pisos e Secções
            </h3>
          </div>
        </div>

        <FloorDraftPanel
          draft={floorDraft}
          subscriptionValue={park.subscriptionValue}
          saving={saving}
          onChange={setFloorDraft}
          onAdd={() => void handleAddFloor()}
        />

        <div className="mt-5 space-y-4">
          {park.floors.map((floor) => (
            <FloorBlock
              key={floor.id}
              floor={floor}
              subscriptionValue={park.subscriptionValue}
              saving={saving}
              sectionDraft={sectionDrafts[floor.id] ?? emptySectionDraftForFloor(floor)}
              editingFloor={editingFloor}
              editingSection={editingSection}
              spotDrafts={spotDrafts}
              onSetSectionDraft={(value) =>
                setSectionDrafts((current) => ({
                  ...current,
                  [floor.id]: value,
                }))
              }
              onEditFloor={setEditingFloor}
              onSaveFloor={() => void handleUpdateFloor()}
              onCancelFloor={() => setEditingFloor(null)}
              onDeleteFloor={() => void handleDeleteFloor(floor.id)}
              onAddSection={() => void handleAddSection(floor.id)}
              onEditSection={setEditingSection}
              onSaveSection={() => void handleUpdateSection()}
              onCancelSection={() => setEditingSection(null)}
              onDeleteSection={(sectionId) =>
                void handleDeleteSection(sectionId)
              }
              onSetSpotDraft={setSpotDraft}
              onAddSpots={(section) => void handleAddSpots(section)}
            />
          ))}
        </div>
      </div>
    </section>
  );
}

type EditableParkFieldProps = {
  label: string;
  value: string;
  icon: ReactNode;
  editing: boolean;
  type?: "text" | "time" | "select";
  onChange: (value: string) => void;
  options?: { label: string; value: string }[];
};

function EditableParkField({
  label,
  value,
  icon,
  editing,
  type = "text",
  onChange,
  options = []
}: EditableParkFieldProps) {
  return (
    <div>
      <p className="mb-2 text-lg font-semibold text-gray-500">{label}</p>

      {editing ? (
        type === "select" ? (
          <select
            value={value}
            onChange={(event) => onChange(event.target.value)}
            className="h-12 w-full rounded-xl border border-gray-300 px-4 text-lg font-semibold outline-none focus:border-emerald-700"
          >
            {options.map((option) => (
              <option key={option.value} value={option.value}>
                {option.label}
              </option>
            ))}
          </select>
        ) : (
          <input
            type={type}
            value={value}
            onChange={(event) => onChange(event.target.value)}
            className="h-12 w-full rounded-xl border border-gray-300 px-4 text-lg font-semibold outline-none focus:border-emerald-700"
          />
        )
      ) : (
        <div className="flex items-center gap-3">
          {icon}
          <span className="text-xl font-bold text-gray-900">
            {options.find((option) => option.value === value)?.label ?? value}
          </span>
        </div>
      )}
    </div>
  );
}

function MetricCard({ label, value }: { label: string; value: string }) {
  return (
    <div className="rounded-xl bg-gray-50 p-4">
      <p className="text-sm font-semibold text-gray-500">{label}</p>
      <p className="mt-1 text-2xl font-bold text-emerald-700">{value}</p>
    </div>
  );
}

type FloorBlockProps = {
  floor: FloorFullInfoDTO;
  subscriptionValue: number | null;
  saving: boolean;
  sectionDraft: SectionDraft;
  editingFloor: NamedEdit | null;
  editingSection: NamedEdit | null;
  spotDrafts: Record<number, SpotBatchDraft>;
  onSetSectionDraft: (value: SectionDraft) => void;
  onEditFloor: (edit: NamedEdit | null) => void;
  onSaveFloor: () => void;
  onCancelFloor: () => void;
  onDeleteFloor: () => void;
  onAddSection: () => void;
  onEditSection: (edit: NamedEdit | null) => void;
  onSaveSection: () => void;
  onCancelSection: () => void;
  onDeleteSection: (sectionId: number) => void;
  onSetSpotDraft: (
    section: SectionFullInfoDTO,
    data: Partial<SpotBatchDraft>
  ) => void;
  onAddSpots: (section: SectionFullInfoDTO) => void;
};

function FloorBlock({
  floor,
  subscriptionValue,
  saving,
  sectionDraft,
  editingFloor,
  editingSection,
  spotDrafts,
  onSetSectionDraft,
  onEditFloor,
  onSaveFloor,
  onCancelFloor,
  onDeleteFloor,
  onAddSection,
  onEditSection,
  onSaveSection,
  onCancelSection,
  onDeleteSection,
  onSetSpotDraft,
  onAddSpots,
}: FloorBlockProps) {
  const isEditingFloor = editingFloor?.id === floor.id;
  const sectionNameAlreadyExists = floorHasSectionWithName(
    floor,
    sectionDraft.name
  );

  const canAddSection =
    isValidSectionDraft(sectionDraft) && !sectionNameAlreadyExists;
  return (
    <article className="rounded-2xl border border-gray-200 p-5">
      <div className="mb-4 flex flex-wrap items-center justify-between gap-3">
        {isEditingFloor ? (
          <div className="flex flex-1 gap-2">
            <input
              value={editingFloor.name}
              onChange={(event) =>
                onEditFloor({ ...editingFloor, name: event.target.value })
              }
              className="h-11 w-full rounded-xl border border-gray-300 px-4 font-semibold outline-none focus:border-emerald-700"
            />
            <IconButton disabled={saving} onClick={onSaveFloor} icon={<Check />} />
            <IconButton disabled={saving} onClick={onCancelFloor} icon={<X />} />
          </div>
        ) : (
          <>
            <div>
              <h4 className="text-lg font-bold text-gray-900">{floor.name}</h4>
              <p className="text-sm text-gray-500">
                {floor.numSpots} {floor.numSpots === 1 ? "lugar" : "lugares"}
              </p>
            </div>
            <div className="flex gap-2">
              <IconButton
                disabled={saving}
                onClick={() => onEditFloor({ id: floor.id, name: floor.name })}
                icon={<Pencil />}
              />
              <IconButton
                danger
                disabled={saving}
                onClick={onDeleteFloor}
                icon={<Trash2 />}
              />
            </div>
          </>
        )}
      </div>

      <div className="space-y-3">
        {floor.sections.map((section) => (
          <SectionBlock
            key={section.id}
            section={section}
            saving={saving}
            editingSection={editingSection}
            spotDraft={spotDrafts[section.id] ?? emptySpotDraft(section)}
            subscriptionValue={subscriptionValue}
            onEditSection={onEditSection}
            onSaveSection={onSaveSection}
            onCancelSection={onCancelSection}
            onDeleteSection={() => onDeleteSection(section.id)}
            onSetSpotDraft={(data) => onSetSpotDraft(section, data)}
            onAddSpots={() => onAddSpots(section)}
          />
        ))}
      </div>

      <div className="mt-4 rounded-2xl border border-dashed border-emerald-200 bg-emerald-50/30 p-4">
        <div className="mb-3 flex flex-wrap items-center justify-between gap-3">
          <p className="font-bold text-emerald-800">Nova secção</p>
          <button
            type="button"
            disabled={saving || !canAddSection}
            onClick={onAddSection}
            className="flex items-center gap-2 rounded-xl border border-emerald-700 bg-white px-4 py-2 text-sm font-semibold text-emerald-700 hover:bg-emerald-50 disabled:opacity-50"
          >
            <Plus className="h-4 w-4" />
            Adicionar secção
          </button>
        </div>

        <SpotBatchEditor
          draft={sectionDraft}
          subscriptionValue={subscriptionValue}
          showSectionName
          onChange={(data) => onSetSectionDraft({ ...sectionDraft, ...data })}
        />
        {sectionNameAlreadyExists && (
          <p className="mt-2 text-sm font-semibold text-red-600">
            Já existe uma secção com esse nome neste piso.
          </p>
        )}
      </div>
    </article>
  );
}

type SectionBlockProps = {
  section: SectionFullInfoDTO;
  saving: boolean;
  editingSection: NamedEdit | null;
  spotDraft: SpotBatchDraft;
  subscriptionValue: number | null;
  onEditSection: (edit: NamedEdit | null) => void;
  onSaveSection: () => void;
  onCancelSection: () => void;
  onDeleteSection: () => void;
  onSetSpotDraft: (data: Partial<SpotBatchDraft>) => void;
  onAddSpots: () => void;
};

function SectionBlock({
  section,
  saving,
  editingSection,
  spotDraft,
  subscriptionValue,
  onEditSection,
  onSaveSection,
  onCancelSection,
  onDeleteSection,
  onSetSpotDraft,
  onAddSpots,
}: SectionBlockProps) {
  const isEditingSection = editingSection?.id === section.id;

  return (
    <div className="rounded-xl bg-gray-50 p-4">
      <div className="flex flex-wrap items-start justify-between gap-3">
        {isEditingSection ? (
          <div className="flex flex-1 gap-2">
            <input
              value={editingSection.name}
              onChange={(event) =>
                onEditSection({
                  ...editingSection,
                  name: event.target.value,
                })
              }
              className="h-10 w-full rounded-lg border border-gray-300 px-3 font-semibold outline-none focus:border-emerald-700"
            />
            <IconButton disabled={saving} onClick={onSaveSection} icon={<Check />} />
            <IconButton disabled={saving} onClick={onCancelSection} icon={<X />} />
          </div>
        ) : (
          <>
            <div>
              <p className="font-bold text-gray-900">{section.name}</p>
              <p className="mt-1 text-sm text-gray-500">
                {section.numSpots} {section.numSpots === 1 ? "lugar" : "lugares"} · {formatSpotSummary(section)}
              </p>
              {(section.spotsPerTypeAndBookable.BOOKABLE ?? 0) > 0 && (
                <p className="mt-1 text-sm font-semibold text-emerald-700">
                  {section.spotsPerTypeAndBookable.BOOKABLE} reserváveis
                </p>
              )}
            </div>
            <div className="flex gap-2">
              <IconButton
                disabled={saving}
                onClick={() =>
                  onEditSection({ id: section.id, name: section.name })
                }
                icon={<Pencil />}
              />
              <IconButton
                danger
                disabled={saving}
                onClick={onDeleteSection}
                icon={<Trash2 />}
              />
            </div>
          </>
        )}
      </div>

      <div className="mt-4 rounded-2xl border border-slate-200 bg-white p-4">
        <div className="mb-3 flex flex-wrap items-center justify-between gap-3">
          <p className="font-semibold text-gray-900">Adicionar lugares</p>
          <button
            type="button"
            disabled={saving || !isValidSpotDraft(spotDraft)}
            onClick={onAddSpots}
            className="flex h-10 items-center justify-center gap-2 rounded-lg bg-emerald-700 px-3 text-sm font-semibold text-white hover:bg-emerald-800 disabled:opacity-50"
          >
            <SquareParking className="h-4 w-4" />
            Adicionar lugares
          </button>
        </div>

        <SpotBatchEditor
          draft={spotDraft}
          subscriptionValue={subscriptionValue}
          onChange={onSetSpotDraft}
        />
      </div>
    </div>
  );
}

type FloorDraftPanelProps = {
  draft: FloorDraft;
  subscriptionValue: number | null;
  saving: boolean;
  onChange: (draft: FloorDraft) => void;
  onAdd: () => void;
};

function FloorDraftPanel({
  draft,
  subscriptionValue,
  saving,
  onChange,
  onAdd,
}: FloorDraftPanelProps) {
  return (
    <div className="rounded-2xl border border-dashed border-emerald-200 bg-emerald-50/30 p-5">
      <div className="mb-4 flex flex-wrap items-end justify-between gap-4">
        <label className="min-w-64 flex-1">
          <span className="mb-2 block font-semibold text-slate-600">
            Novo piso
          </span>
          <input
            value={draft.name}
            onChange={(event) =>
              onChange({ ...draft, name: event.target.value })
            }
            placeholder="Ex: Piso 2"
            className="h-12 w-full rounded-xl border border-slate-300 bg-white px-4 text-lg outline-none focus:border-emerald-600"
          />
        </label>

        <button
          type="button"
          disabled={saving || !draft.name.trim() || !isValidSectionDraft(draft.section)}
          onClick={onAdd}
          className="flex h-12 items-center gap-2 rounded-xl bg-emerald-700 px-5 text-sm font-semibold text-white hover:bg-emerald-800 disabled:opacity-50"
        >
          <Plus className="h-4 w-4" />
          Adicionar piso
        </button>
      </div>

      <SpotBatchEditor
        draft={draft.section}
        subscriptionValue={subscriptionValue}
        showSectionName
        onChange={(data) =>
          onChange({
            ...draft,
            section: {
              ...draft.section,
              ...data,
            },
          })
        }
      />
    </div>
  );
}

type SpotBatchEditorProps = {
  draft: SpotBatchDraft & Partial<Pick<SectionDraft, "name">>;
  subscriptionValue: number | null;
  showSectionName?: boolean;
  onChange: (data: Partial<SectionDraft>) => void;
};

function SpotBatchEditor({
  draft,
  subscriptionValue,
  showSectionName = false,
  onChange,
}: SpotBatchEditorProps) {
  const [showSpecialSpots, setShowSpecialSpots] = useState(true);
  const totalSpots = draft.endSpot >= draft.startSpot
    ? draft.endSpot - draft.startSpot + 1
    : 0;
  const allSpotsHaveSpecialType =
    totalSpots > 0 &&
    getOccupiedSpecialSpotNumbers(draft).size >= totalSpots;

  function updateDraft(data: Partial<SectionDraft>) {
    onChange(data);
  }

  function updateStartSpot(value: number) {
    updateDraft({
      startSpot: value,
      endSpot: Math.max(value, draft.endSpot),
      spotRanges: draft.spotRanges.filter((range) => range.end >= value),
      reservableRanges: draft.reservableRanges.filter((range) => range.end >= value),
    });
  }

  function updateEndSpot(value: number) {
    const nextEnd = Math.max(value, draft.startSpot);

    updateDraft({
      endSpot: nextEnd,
      spotRanges: draft.spotRanges.filter((range) => range.start <= nextEnd),
      reservableRanges: draft.reservableRanges.filter((range) => range.start <= nextEnd),
    });
  }

  function getFirstAvailableSpecialSpot() {
    for (let spot = draft.startSpot; spot <= draft.endSpot; spot++) {
      const occupied = draft.spotRanges.some((range) =>
        rangesOverlap(spot, spot, range.start, range.end)
      );

      if (!occupied) return spot;
    }

    return null;
  }

  function addSpotRange(type: Exclude<SpotType, "STANDARD">) {
    const firstAvailableSpot = getFirstAvailableSpecialSpot();
    if (firstAvailableSpot === null) return;

    updateDraft({
      spotRanges: [
        ...draft.spotRanges,
        {
          id: makeId(),
          type,
          start: firstAvailableSpot,
          end: firstAvailableSpot,
        },
      ],
    });
  }

  function updateSpotRange(rangeId: string, data: Partial<SpotRangeDraft>) {
    updateDraft({
      spotRanges: draft.spotRanges.map((range) =>
        range.id === rangeId ? clampSpotRange(draft, { ...range, ...data }) : range
      ),
    });
  }

  function removeSpotRange(rangeId: string) {
    updateDraft({
      spotRanges: draft.spotRanges.filter((range) => range.id !== rangeId),
    });
  }

  function addReservableRange() {
    updateDraft({
      reservableRanges: [
        ...draft.reservableRanges,
        {
          id: makeId(),
          start: draft.startSpot,
          end: draft.startSpot,
        },
      ],
    });
  }

  function updateReservableRange(
    rangeId: string,
    data: Partial<ReservableRangeDraft>
  ) {
    updateDraft({
      reservableRanges: draft.reservableRanges.map((range) =>
        range.id === rangeId ? clampReservableRange(draft, { ...range, ...data }) : range
      ),
    });
  }

  function removeReservableRange(rangeId: string) {
    updateDraft({
      reservableRanges: draft.reservableRanges.filter((range) => range.id !== rangeId),
    });
  }

  return (
    <div className="rounded-2xl border border-slate-200 bg-gray-50 p-5">
      <div className={`grid grid-cols-1 gap-4 ${
        showSectionName
          ? "md:grid-cols-[1fr_1fr_1fr_1fr]"
          : "md:grid-cols-[1fr_1fr_1fr]"
      }`}>
        {showSectionName && (
          <label>
            <span className="mb-2 block font-semibold text-slate-600">
              Nome da secção
            </span>
            <input
              type="text"
              value={draft.name ?? ""}
              onChange={(event) => updateDraft({ name: event.target.value })}
              placeholder="Ex: Setor A"
              className="h-12 w-full rounded-xl border border-slate-300 bg-white px-4 text-lg outline-none focus:border-emerald-600"
            />
          </label>
        )}

        <label>
          <span className="mb-2 block font-semibold text-slate-600">
            Prefixo dos lugares
          </span>
          <input
            type="text"
            value={draft.prefix}
            onChange={(event) => updateDraft({ prefix: event.target.value })}
            placeholder="Ex: A-"
            className="h-12 w-full rounded-xl border border-slate-300 bg-white px-4 text-lg outline-none focus:border-emerald-600"
          />
        </label>

        <label>
          <span className="mb-2 block font-semibold text-slate-600">
            Lugar inicial
          </span>
          <input
            type="number"
            min={0}
            step={1}
            value={draft.startSpot}
            onChange={(event) => updateStartSpot(Number(event.target.value))}
            className="h-12 w-full rounded-xl border border-slate-300 bg-white px-4 text-lg outline-none focus:border-emerald-600"
          />
        </label>

        <label>
          <span className="mb-2 block font-semibold text-slate-600">
            Lugar final
          </span>
          <input
            type="number"
            min={draft.startSpot}
            step={1}
            value={draft.endSpot}
            onChange={(event) => updateEndSpot(Number(event.target.value))}
            className="h-12 w-full rounded-xl border border-slate-300 bg-white px-4 text-lg outline-none focus:border-emerald-600"
          />
        </label>
      </div>

      <div className="mt-4 rounded-xl bg-white px-4 py-3 text-sm font-semibold text-slate-600">
        Serão criados {totalSpots} {totalSpots === 1 ? "lugar" : "lugares"}:{" "}
        <span className="text-emerald-700">
          {draft.prefix}
          {String(draft.startSpot).padStart(2, "0")}
          {draft.endSpot > draft.startSpot
            ? ` a ${draft.prefix}${String(draft.endSpot).padStart(2, "0")}`
            : ""}
        </span>
      </div>

      <button
        type="button"
        onClick={() => setShowSpecialSpots(!showSpecialSpots)}
        className="mt-4 flex h-12 w-full items-center justify-between rounded-xl border border-slate-300 bg-white px-5 font-semibold text-slate-700"
      >
        Definir tipos especiais e lugares reserváveis
        {showSpecialSpots ? (
          <ChevronUp className="h-5 w-5" />
        ) : (
          <ChevronDown className="h-5 w-5" />
        )}
      </button>

      {showSpecialSpots && (
        <div className="mt-4 rounded-2xl border border-slate-200 bg-white p-5">
          <div className="space-y-4">
            {draft.spotRanges.map((range) => (
              <div
                key={range.id}
                className="grid grid-cols-1 items-center gap-3 md:grid-cols-[180px_40px_1fr_40px_1fr_auto]"
              >
                <div className="flex items-center gap-2 font-semibold text-slate-600">
                  {range.type === "ELECTRIC" && <Zap className="h-4 w-4 text-yellow-500" />}
                  {range.type === "MOTO" && <Bike className="h-4 w-4 text-orange-500" />}
                  {range.type === "REDUCED_MOBILITY" && (
                    <Accessibility className="h-4 w-4 text-blue-600" />
                  )}
                  {spotTypeLabels[range.type]}
                </div>

                <span className="font-semibold text-slate-600">De</span>

                <input
                  type="number"
                  min={draft.startSpot}
                  max={draft.endSpot}
                  step={1}
                  value={range.start}
                  onChange={(event) =>
                    updateSpotRange(range.id, {
                      start: Number(event.target.value),
                    })
                  }
                  className="h-10 rounded-lg border border-slate-300 px-3 outline-none focus:border-emerald-600"
                />

                <span className="font-semibold text-slate-600">Até</span>

                <input
                  type="number"
                  min={draft.startSpot}
                  max={draft.endSpot}
                  step={1}
                  value={range.end}
                  onChange={(event) =>
                    updateSpotRange(range.id, {
                      end: Number(event.target.value),
                    })
                  }
                  className="h-10 rounded-lg border border-slate-300 px-3 outline-none focus:border-emerald-600"
                />

                <button
                  type="button"
                  onClick={() => removeSpotRange(range.id)}
                  className="rounded-lg p-2 text-red-500 hover:bg-red-50"
                >
                  <Trash2 className="h-4 w-4" />
                </button>
              </div>
            ))}

            {draft.reservableRanges.map((range) => (
              <div
                key={range.id}
                className="grid grid-cols-1 items-center gap-3 md:grid-cols-[180px_40px_1fr_40px_1fr_auto]"
              >
                <div className="flex items-center gap-2 font-semibold text-purple-600">
                  <Users className="h-4 w-4" />
                  Reservável
                </div>

                <span className="font-semibold text-slate-600">De</span>

                <input
                  type="number"
                  min={draft.startSpot}
                  max={draft.endSpot}
                  step={1}
                  value={range.start}
                  onChange={(event) =>
                    updateReservableRange(range.id, {
                      start: Number(event.target.value),
                    })
                  }
                  className="h-10 rounded-lg border border-slate-300 px-3 outline-none focus:border-purple-600"
                />

                <span className="font-semibold text-slate-600">Até</span>

                <input
                  type="number"
                  min={draft.startSpot}
                  max={draft.endSpot}
                  step={1}
                  value={range.end}
                  onChange={(event) =>
                    updateReservableRange(range.id, {
                      end: Number(event.target.value),
                    })
                  }
                  className="h-10 rounded-lg border border-slate-300 px-3 outline-none focus:border-purple-600"
                />

                <button
                  type="button"
                  onClick={() => removeReservableRange(range.id)}
                  className="rounded-lg p-2 text-red-500 hover:bg-red-50"
                >
                  <Trash2 className="h-4 w-4" />
                </button>
              </div>
            ))}
          </div>

          <div className="mt-5 grid grid-cols-1 gap-3 border-t pt-4 md:grid-cols-4">
            {Object.entries(specialSpotTypeLabels).map(([type, label]) => (
              <button
                key={type}
                type="button"
                disabled={allSpotsHaveSpecialType}
                onClick={() => addSpotRange(type as Exclude<SpotType, "STANDARD">)}
                className="h-10 rounded-lg border border-dashed border-emerald-300 font-semibold text-emerald-700 hover:bg-emerald-50 disabled:opacity-50"
              >
                {label}
              </button>
            ))}

            {(subscriptionValue ?? 0) > 0 && (
              <button
                type="button"
                onClick={addReservableRange}
                className="h-10 rounded-lg border border-dashed border-purple-500 font-semibold text-purple-600 hover:bg-purple-50"
              >
                Reservável
              </button>
            )}
          </div>
        </div>
      )}
    </div>
  );
}

function getOccupiedSpecialSpotNumbers(draft: SpotBatchDraft) {
  const occupied = new Set<number>();

  draft.spotRanges.forEach((range) => {
    for (let spot = range.start; spot <= range.end; spot++) {
      occupied.add(spot);
    }
  });

  return occupied;
}

function clampSpotRange(
  draft: SpotBatchDraft,
  range: SpotRangeDraft
): SpotRangeDraft {
  let start = Math.max(draft.startSpot, range.start);
  let end = Math.min(draft.endSpot, range.end);

  if (start > end) {
    end = start;
  }

  const hasOverlap = draft.spotRanges.some((otherRange) => {
    if (otherRange.id === range.id) return false;

    return rangesOverlap(start, end, otherRange.start, otherRange.end);
  });

  if (hasOverlap) return range;

  return {
    ...range,
    start,
    end,
  };
}

function clampReservableRange(
  draft: SpotBatchDraft,
  range: ReservableRangeDraft
): ReservableRangeDraft {
  let start = Math.max(draft.startSpot, range.start);
  let end = Math.min(draft.endSpot, range.end);

  if (start > end) {
    end = start;
  }

  return {
    ...range,
    start,
    end,
  };
}

function IconButton({
  icon,
  onClick,
  disabled,
  danger = false,
}: {
  icon: ReactNode;
  onClick: () => void;
  disabled?: boolean;
  danger?: boolean;
}) {
  return (
    <button
      type="button"
      disabled={disabled}
      onClick={onClick}
      className={`rounded-lg p-2 transition disabled:opacity-50 ${
        danger
          ? "text-red-500 hover:bg-red-50"
          : "text-gray-600 hover:bg-emerald-50 hover:text-emerald-700"
      }`}
    >
      <span className="[&>svg]:h-5 [&>svg]:w-5">{icon}</span>
    </button>
  );
}
