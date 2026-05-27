import { useState } from "react";
import { Calendar } from "lucide-react";
import OccupancyHistoryChart from "./OccupancyHistoryChart";
import type { SpotType } from "../services/analyticsService";

type TimeRange = "day" | "week" | "month";

const spotTypes = [
  { label: "Todos", value: null },
  { label: "Normal", value: "STANDARD" },
  { label: "Elétrico", value: "ELECTRIC" },
  { label: "Mobilidade Reduzida", value: "REDUCED_MOBILITY" },
  { label: "Mota", value: "MOTO" },
] as const;

type OccupancyHistorySectionProps = {
  availableSpotTypes: SpotType[];
};

export default function OccupancyHistorySection({
  availableSpotTypes,
}: OccupancyHistorySectionProps) {
  const [timeRange, setTimeRange] = useState<TimeRange>("day");
  const [selectedType, setSelectedType] = useState<SpotType | null>(null);
  const [selectedDay, setSelectedDay] = useState(getToday());
  const [selectedWeek, setSelectedWeek] = useState(getCurrentWeek());
  const [selectedMonth, setSelectedMonth] = useState(getCurrentMonth());

  return (
    <section className="card">
      <div className="space-y-5 mb-6">
        <div className="flex items-center gap-3">
          {(["day", "week", "month"] as TimeRange[]).map((range) => (
            <button
              key={range}
              type="button"
              onClick={() => setTimeRange(range)}
              className={`btn-range ${
                timeRange === range ? "btn-range--active" : "btn-range--inactive"
              }`}
            >
              {range === "day" && "Dia"}
              {range === "week" && "Semana"}
              {range === "month" && "Mês"}
            </button>
          ))}

          <label className="flex items-center gap-2 px-4 py-2 rounded-lg border border-gray-200 text-sm text-gray-600">
            <Calendar size={16} />

            {timeRange === "day" && (
              <input
                type="date"
                value={selectedDay}
                max={getToday()}
                onChange={(e) => setSelectedDay(e.target.value)}
                className="outline-none bg-transparent"
              />
            )}

            {timeRange === "week" && (
              <input
                type="week"
                value={selectedWeek}
                max={getCurrentWeek()}
                onChange={(e) => setSelectedWeek(e.target.value)}
                className="outline-none bg-transparent"
              />
            )}

            {timeRange === "month" && (
              <input
                type="month"
                value={selectedMonth}
                max={getCurrentMonth()}
                onChange={(e) => setSelectedMonth(e.target.value)}
                className="outline-none bg-transparent"
              />
            )}
          </label>
        </div>

        <div className="flex flex-wrap items-center gap-5">
          {spotTypes
            .filter((type) => type.value === null || availableSpotTypes.includes(type.value))
            .map((type) => (
            <button
              key={type.label}
              type="button"
              onClick={() => setSelectedType(type.value)}
              className="flex items-center gap-2 text-sm font-semibold text-gray-600 cursor-pointer"
            >
              <span
                className={`w-3 h-3 rounded-full ${
                  selectedType === type.value
                    ? "bg-primary ring-2 ring-primary-muted"
                    : "bg-gray-400"
                }`}
              />
              {type.label}
            </button>
          ))}
        </div>
      </div>

      <OccupancyHistoryChart
        selectedType={selectedType}
        timeRange={timeRange}
        selectedDay={selectedDay}
        selectedWeek={selectedWeek}
        selectedMonth={selectedMonth}
      />
    </section>
  );
}

function getToday() {
  const date = new Date();

  return `${date.getFullYear()}-${String(
    date.getMonth() + 1
  ).padStart(2, "0")}-${String(date.getDate()).padStart(2, "0")}`;
}

function getCurrentMonth() {
  const date = new Date();

  return `${date.getFullYear()}-${String(
    date.getMonth() + 1
  ).padStart(2, "0")}`;
}

function getCurrentWeek() {
  const today = new Date();
  const cur = new Date(today.getFullYear(), today.getMonth(), today.getDate());
  const curDay = cur.getDay() || 7;

  cur.setDate(cur.getDate() + 4 - curDay);

  const isoYear = cur.getFullYear();
  const jan4 = new Date(isoYear, 0, 4);
  const jan4Day = jan4.getDay() || 7;

  const firstMon = new Date(jan4);
  firstMon.setDate(jan4.getDate() - jan4Day + 1);

  const week =
    Math.floor((cur.getTime() - firstMon.getTime()) / (7 * 24 * 60 * 60 * 1000)) + 1;

  return `${isoYear}-W${String(week).padStart(2, "0")}`;
}