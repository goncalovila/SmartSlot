import { useEffect } from "react";
import { Client } from "@stomp/stompjs";
import SockJS from "sockjs-client";
import type { AlertDTO } from "../types/alert";

export function useAlertsLive(
  parkId: number | null | undefined,
  onAlert: (alert: AlertDTO) => void,
  topicPrefix = "/topic/alerts/manager/"
) {
  useEffect(() => {
    if (!parkId) return;

    const client = new Client({
      webSocketFactory: () => {
        const base = `${window.location.protocol}//${window.location.host}/ws`;
        return new SockJS(base);
      },
      reconnectDelay: 5000,
      onConnect: () => {
        client.subscribe(`${topicPrefix}${parkId}`, (msg) => {
          try {
            onAlert(JSON.parse(msg.body) as AlertDTO);
          } catch (error) {
            console.error("Invalid alert websocket message:", error);
          }
        });
      },
      onStompError: (frame) => {
        console.error("Broker Error:", frame.headers["message"]);
      },
    });

    client.activate();

    return () => {
      client.deactivate();
    };
  }, [parkId, onAlert, topicPrefix]);
}
