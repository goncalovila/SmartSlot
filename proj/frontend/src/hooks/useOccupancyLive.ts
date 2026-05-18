import { useEffect, useState } from "react";
import { Client } from "@stomp/stompjs";
import SockJS from "sockjs-client";
import type { OccupancyDashboardDTO } from "../types/occupancy";

export function useOccupancyLive(
    parkId: number | null,
    initial: OccupancyDashboardDTO | null,
    topicPrefix = "/topic/occupancy/"
) {
    const [data, setData] = useState<OccupancyDashboardDTO | null>(initial);

    useEffect(() => {
        setData(initial);
    }, [initial]);

    useEffect(() => {
        if (!parkId) return;

        const client = new Client({
            webSocketFactory: () => {
                const base = `${window.location.protocol}//${window.location.host}/ws`;
                return new SockJS(base);
            },
            reconnectDelay: 5000,
            onConnect: () => {
                console.debug("[WS] connected →", `${topicPrefix}${parkId}`);
                client.subscribe(`${topicPrefix}${parkId}`, (msg) => {
                    console.debug("[WS] message received on", `${topicPrefix}${parkId}`);
                    setData(JSON.parse(msg.body));
                });
            },
            onDisconnect: () => {
                console.debug("[WS] disconnected from", `${topicPrefix}${parkId}`);
            },
            onStompError: (frame) => {
                console.error("[WS] broker error:", frame.headers['message']);
            }
        });

        client.activate();

        return () => {
            client.deactivate();
        };
    }, [parkId]);

    return data;
}