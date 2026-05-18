import { useEffect, useState } from "react";
import { Client } from "@stomp/stompjs";
import SockJS from "sockjs-client";
import type { OccupancySummaryDTO, OccupancyDashboardDTO } from "../types/occupancy";

function toSummary(dto: OccupancyDashboardDTO): OccupancySummaryDTO {
    const types = [dto.standard, dto.electric, dto.reducedMobility, dto.moto];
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

export function useParksLive(initial: OccupancySummaryDTO[]): OccupancySummaryDTO[] {
    const [parks, setParks] = useState<OccupancySummaryDTO[]>(initial);

    const parkIdsKey = initial.map(p => p.id).join(",");

    useEffect(() => {
        setParks(initial);
    }, [parkIdsKey]);

    useEffect(() => {
        if (initial.length === 0) return;

        const client = new Client({
            webSocketFactory: () =>
                new SockJS(`${window.location.protocol}//${window.location.host}/ws`),
            reconnectDelay: 5000,
            onConnect: () => {
                initial.forEach(park => {
                    client.subscribe(`/topic/occupancy/${park.id}`, (msg) => {
                        const dto: OccupancyDashboardDTO = JSON.parse(msg.body);
                        setParks(prev => prev.map(p => p.id === dto.id ? toSummary(dto) : p));
                    });
                });
            },
        });

        client.activate();
        return () => { client.deactivate(); };
    }, [parkIdsKey]);

    return parks;
}
