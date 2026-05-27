import { useCallback, useEffect, useState } from "react";
import {
  Area,
  AreaChart,
  CartesianGrid,
  ResponsiveContainer,
  Tooltip,
  XAxis,
  YAxis,
} from "recharts";
import {
  getOccupancyHistory,
  getCurrentOccupancy,
  getLiveOccupancyHistory,
  type SpotType,
} from "../services/analyticsService";

type ChartMode = "live" | "filters";
type TimeRange = "day" | "week" | "month";

type OccupancyHistoryPoint = {
  time: string;
  occupiedSpots: number;
};

type OccupancyHistoryResponse = {
  type: SpotType | null;
  totalSpots: number;
  isLive: boolean;
  openTime: string;
  closureTime: string;
  points: OccupancyHistoryPoint[];
};

type CurrentOccupancyResponse = {
  occupiedSpots: number;
  timestamp: string;
};

type ChartPoint = {
  time: number;
  occupiedSpots: number;
};

type OccupancyHistoryChartProps = {
  mode?: ChartMode;
  pollingIntervalMs?: number;

  parkId?: number;

  selectedType?: SpotType | null;
  timeRange?: TimeRange;
  selectedDay?: string;
  selectedWeek?: string;
  selectedMonth?: string;
};

export default function OccupancyHistoryChart({
  mode = "filters",
  pollingIntervalMs = 30000,
  parkId,
  selectedType = null,
  timeRange = "day",
  selectedDay = new Date().toISOString().split("T")[0],
  selectedWeek = "",
  selectedMonth = new Date().toISOString().slice(0, 7),
}: OccupancyHistoryChartProps) {
  const [data, setData] = useState<ChartPoint[]>([]);
  const [totalSpots, setTotalSpots] = useState(0);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [openTime, setOpenTime] = useState("08:00");
  const [closureTime, setClosureTime] = useState("22:00");

  const fetchHistory= useCallback(async () => {
    setLoading(true);
    setError(null);

    try {
      const today = new Date().toISOString().split("T")[0];

      let startDate: string;
      let endDate: string | undefined;

      if (timeRange === "day") {
        startDate = selectedDay;
        endDate = selectedDay === today ? undefined : selectedDay;
      } else if (timeRange === "week") {
        const range = getWeekDateRange(selectedWeek);
        startDate = range.startDate;
        endDate = range.endDate;
      } else {
        const range = getMonthDateRange(selectedMonth);
        startDate = range.startDate;
        endDate = range.endDate;
      }

      const response = (await getOccupancyHistory(
        selectedType,
        startDate,
        endDate,
        false
      )) as OccupancyHistoryResponse;

      setTotalSpots(response.totalSpots);
      setOpenTime(response.openTime);
      setClosureTime(response.closureTime);

      setData(
        (response.points ?? []).map((point) => ({
          time: toTimestamp(point.time),
          occupiedSpots: point.occupiedSpots,
        }))
      );
    } catch (err) {
      setError(
        err instanceof Error
          ? err.message
          : "Erro ao carregar histórico de ocupação."
      );
    } finally {
      setLoading(false);
    }
  }, [timeRange, selectedDay, selectedWeek, selectedMonth, selectedType]);

  const LIVE_BUCKET_MINUTES = 5;

  function floorToBucket(timestamp: number, bucketMinutes: number) {
    const bucketMs = bucketMinutes * 60 * 1000;
    return Math.floor(timestamp / bucketMs) * bucketMs;
  }

  const fetchLiveData = useCallback(async () => {
    if (parkId === undefined) return;

    setError(null);

    try {
      const response = (await getCurrentOccupancy(
        parkId
      )) as CurrentOccupancyResponse;

      const bucketTime = floorToBucket(
        toTimestamp(response.timestamp),
        LIVE_BUCKET_MINUTES
      );

      const newPoint: ChartPoint = {
        time: bucketTime,
        occupiedSpots: response.occupiedSpots,
      };

      setData((prev) => {
        const existingIndex = prev.findIndex(
          (point) => point.time === newPoint.time
        );

        if (existingIndex !== -1) {
          const updated = [...prev];

          updated[existingIndex] = newPoint;

          return updated;
        }

        return [...prev, newPoint].sort((a, b) => a.time - b.time);
      });
    } catch (err) {
      setError(
        err instanceof Error
          ? err.message
          : "Erro ao carregar ocupação atual."
      );
    }
  }, [parkId]);

  const fetchLiveHistory = useCallback(async () => {
      if (!parkId) return;

    setLoading(true);
    setError(null);

    try {
      const response = (await getLiveOccupancyHistory(
        parkId
      )) as OccupancyHistoryResponse;

      setTotalSpots(response.totalSpots);
      setOpenTime(response.openTime);
      setClosureTime(response.closureTime);

      setData(
        (response.points ?? []).map((point) => ({
          time: toTimestamp(point.time),
          occupiedSpots: point.occupiedSpots,
        }))
      );
    } catch (err) {
      setError(
        err instanceof Error
          ? err.message
          : "Erro ao carregar histórico live."
      );
    } finally {
      setLoading(false);
    }
  }, [parkId]);

  useEffect(() => {
    if (mode === "filters") {
      fetchHistory();
    }
  }, [mode, fetchHistory]);

  useEffect(() => {
    if (mode !== "live") return;

    fetchLiveHistory();

    const id = window.setInterval(fetchLiveData, pollingIntervalMs);

    return () => window.clearInterval(id);
  }, [mode, pollingIntervalMs, fetchLiveData, fetchLiveHistory]);

  return (
    <div className="card w-full !p-4 sm:!p-6">
      <div className="mb-4 sm:mb-6">
        <h2 className="text-lg font-semibold text-primary">
          Histórico de Ocupação
        </h2>

        <p className="status-loading">
          {mode === "live"
            ? "Ocupação atual do parque em tempo real"
            : "Tendências históricas de disponibilidade neste local"}
        </p>

        {totalSpots > 0 && (
          <p className="text-xs text-gray-400 mt-1">
            Total de lugares: {totalSpots}
          </p>
        )}
      </div>

      {loading && <p className="status-loading">A carregar...</p>}
      {error && <p className="status-error">{error}</p>}

      {!loading && !error && data.length > 0 && (
        <div className="h-[280px] sm:h-[320px] w-full">
          <ResponsiveContainer width="100%" height="100%">
            <AreaChart data={data}>
              <defs>
                <linearGradient
                  id="occupancyGradient"
                  x1="0"
                  y1="0"
                  x2="0"
                  y2="1"
                >
                  <stop offset="5%" stopColor="#15803d" stopOpacity={0.25} />
                  <stop offset="95%" stopColor="#15803d" stopOpacity={0} />
                </linearGradient>
              </defs>

              <CartesianGrid strokeDasharray="3 3" vertical />

              <XAxis
                dataKey="time"
                type="number"
                scale="time"
                domain={getXAxisDomain()}
                ticks={getXAxisTicks()}
                tickFormatter={formatXAxis}
                tick={{ fontSize: 12 }}
              />

              <YAxis
                domain={[0, totalSpots || "auto"]}
                tick={{ fontSize: 12 }}
              />

              <Tooltip
                labelFormatter={(value) => formatXAxis(Number(value))}
                formatter={(value) => [`${value} lugares`, "Ocupação"]}
              />

              <Area
                type="monotone"
                dataKey="occupiedSpots"
                stroke="#15803d"
                fill="url(#occupancyGradient)"
                strokeWidth={2}
              />
            </AreaChart>
          </ResponsiveContainer>
        </div>
      )}

      {!loading && !error && data.length === 0 && (
        <p className="status-loading">Sem dados para apresentar.</p>
      )}
    </div>
  );

  function toTimestamp(timestamp: string) {
    return new Date(timestamp).getTime();
  }

  function buildDateTime(date: string, hour: string) {
    return new Date(`${date}T${hour}`).getTime();
  }

  function getOperationalDomain(date: string): [number, number] {
    const start = buildDateTime(date, openTime);
    let end = buildDateTime(date, closureTime);

    if (end <= start) {
      end += 24 * 60 * 60 * 1000;
    }

    return [start, end];
  }

  function formatXAxis(value: number) {
    const date = new Date(value);

    if (timeRange === "day" || mode === "live") {
      return date.toLocaleTimeString("pt-PT", {
        hour: "2-digit",
        minute: "2-digit",
      });
    }

    if (timeRange === "week") {
      return date.toLocaleDateString("pt-PT", {
        weekday: "short",
      });
    }

    return date.toLocaleDateString("pt-PT", {
      day: "2-digit",
      month: "short",
    });
  }

  function getXAxisDomain(): [number, number] {
    if (mode === "live") {
      const today = formatDate(new Date());
      return getOperationalDomain(today);
    }

    if (timeRange === "day") {
      return getOperationalDomain(selectedDay);
    }

    if (timeRange === "week") {
      const range = getWeekDateRange(selectedWeek);

      return [
        buildDateTime(range.startDate, openTime),
        getOperationalDomain(range.endDate)[1],
      ];
    }

    const range = getMonthDateRange(selectedMonth);

    return [
      buildDateTime(range.startDate, openTime),
      getOperationalDomain(range.endDate)[1],
    ];
  }

  function getXAxisTicks() {
    if (timeRange === "day" || mode === "live") {
      const date = mode === "live" ? formatDate(new Date()) : selectedDay;
      const [start, end] = getOperationalDomain(date);

      const ticks: number[] = [];
      const step = 2 * 60 * 60 * 1000;

      for (let time = start; time <= end; time += step) {
        ticks.push(time);
      }

      if (!ticks.includes(end)) {
        ticks.push(end);
      }

      return ticks;
    }

    if (timeRange === "week") {
      const range = getWeekDateRange(selectedWeek);
      const start = new Date(`${range.startDate}T${openTime}`);
      const end = new Date(getOperationalDomain(range.endDate)[1]);

      const days =
        Math.floor(
          (new Date(`${range.endDate}T00:00:00`).getTime() -
            new Date(`${range.startDate}T00:00:00`).getTime()) /
            (24 * 60 * 60 * 1000)
        ) + 1;

      return Array.from({ length: days }, (_, index) => {
        const date = new Date(start);
        date.setDate(start.getDate() + index);
        return date.getTime();
      }).filter((tick) => tick <= end.getTime());
    }

    const range = getMonthDateRange(selectedMonth);
    const start = new Date(`${range.startDate}T${openTime}`);
    const end = new Date(getOperationalDomain(range.endDate)[1]);
    const ticks: number[] = [];

    for (
      let date = new Date(start);
      date <= end;
      date.setDate(date.getDate() + 5)
    ) {
      ticks.push(date.getTime());
    }

    const lastTick = end.getTime();

    if (!ticks.includes(lastTick)) {
      ticks.push(lastTick);
    }

    return ticks;
  }
}

function getWeekDateRange(weekValue: string) {
  const [yearString, weekString] = weekValue.split("-W");

  const year = Number(yearString);
  const week = Number(weekString);

  const jan4 = new Date(year, 0, 4);
  const jan4Day = jan4.getDay() || 7;

  const firstMon = new Date(jan4);
  firstMon.setDate(jan4.getDate() - jan4Day + 1);

  const startDate = new Date(firstMon);
  startDate.setDate(firstMon.getDate() + (week - 1) * 7);

  const endDate = new Date(startDate);
  endDate.setDate(startDate.getDate() + 6);

  const formattedEndDate = formatDate(endDate);

  return {
    startDate: formatDate(startDate),
    endDate: clampEndDateToToday(formattedEndDate),
  };
}

function getMonthDateRange(monthValue: string) {
  const [yearString, monthString] = monthValue.split("-");

  const year = Number(yearString);
  const month = Number(monthString);

  const startDate = formatDate(new Date(year, month - 1, 1));
  const endDate = formatDate(new Date(year, month, 0));

  return {
    startDate,
    endDate: clampEndDateToToday(endDate),
  };
}

function formatDate(date: Date) {
  return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(
    2,
    "0"
  )}-${String(date.getDate()).padStart(2, "0")}`;
}

function getToday() {
  return formatDate(new Date());
}

function clampEndDateToToday(endDate: string) {
  const today = getToday();

  return endDate > today ? today : endDate;
}