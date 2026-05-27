import { useEffect, useRef, useState } from "react";
import { Client } from "@stomp/stompjs";
import SockJS from "sockjs-client";
import type { OccupancySummaryDTO, OccupancyDashboardDTO, SpotType } from "../types/occupancy";

const FILTER_KEY: Partial<Record<SpotType, keyof Pick<OccupancyDashboardDTO, "standard" | "electric" | "reducedMobility" | "moto">>> = {
    ELECTRIC: "electric",
    REDUCED_MOBILITY: "reducedMobility",
    MOTO: "moto",
};

export function toSummary(dto: OccupancyDashboardDTO, filter: SpotType | null): OccupancySummaryDTO {
    const key = filter ? FILTER_KEY[filter] : null;
    const types = key ? [dto[key]] : [dto.standard, dto.electric, dto.reducedMobility, dto.moto];
    const activeCount = types.reduce((s, t) => s + (t?.activeCount ?? 0), 0);
    const available = types.reduce((s, t) => s + (t?.availableCount ?? 0), 0);
    return {
        id: dto.id,
        name: dto.name,
        address: dto.address,
        activeCount,
        occupiedCount: activeCount - available,
        available,
    };
}

export function useParksLive(initial: OccupancySummaryDTO[], filter: SpotType | null): OccupancySummaryDTO[] {
    const [overrides, setOverrides] = useState<Record<number, OccupancySummaryDTO>>({});
    // Ref so the WS callback always reads the current filter without re-subscribing.
    const filterRef = useRef(filter);

    const parkIdsKey = initial.map(p => p.id).join(",");

    useEffect(() => { filterRef.current = filter; }, [filter]);

    useEffect(() => {
        setOverrides({});
    }, [parkIdsKey, filter]);

    useEffect(() => {
        if (initial.length === 0) return;

        const client = new Client({
            webSocketFactory: () =>
                new SockJS(`${window.location.protocol}//${window.location.host}/ws`),
            reconnectDelay: 5000,
            onConnect: () => {
                initial.forEach(park => {
                    client.subscribe(`/topic/occupancy/${park.id}`, (msg) => {
                        const dto: OccupancyDashboardDTO = JSON.parse(msg.body) as OccupancyDashboardDTO;
                        setOverrides(prev => ({ ...prev, [dto.id]: toSummary(dto, filterRef.current) }));
                    });
                });
            },
        });

        client.activate();
        return () => { client.deactivate(); };
    }, [parkIdsKey]);

    return initial.map(p => overrides[p.id] ?? p);
}
