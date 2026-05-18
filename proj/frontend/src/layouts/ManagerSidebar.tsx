import { NavLink } from "react-router-dom";
import { LayoutDashboard, BarChart3, CreditCard, BellRing, Lock, type LucideIcon } from "lucide-react";
import { useCallback, useEffect, useState } from "react";
import { useAlertsLive } from "../hooks/useAlertsLive.ts";
import { getManagerActiveAlerts } from "../services/alertService.ts";
import type { AlertDTO } from "../types/alert.ts";

type MenuItem = {
  path: string;
  label: string;
  icon: LucideIcon;
  privateOnly?: boolean;
  alertBadge?: boolean;
};

type ManagerSidebarProps = {
  isPrivatePark: boolean;
  parkId?: number | null;
};

export default function ManagerSidebar({
  isPrivatePark,
  parkId = null,
}: ManagerSidebarProps) {
  const [activeAlertIds, setActiveAlertIds] = useState<Set<number>>(
    () => new Set()
  );

  const activeAlertsCount = activeAlertIds.size;

  const handleLiveAlert = useCallback((alert: AlertDTO) => {
    setActiveAlertIds((previousIds) => {
      const nextIds = new Set(previousIds);

      if (alert.resolved) {
        nextIds.delete(alert.id);
      } else {
        nextIds.add(alert.id);
      }

      return nextIds;
    });
  }, []);

  useAlertsLive(parkId, handleLiveAlert);

  useEffect(() => {
    let mounted = true;

    async function loadActiveAlerts() {
      try {
        const alerts = await getManagerActiveAlerts();
        if (mounted) {
          setActiveAlertIds(new Set(alerts.map((alert) => alert.id)));
        }
      } catch {
        if (mounted) {
          setActiveAlertIds(new Set());
        }
      }
    }

    void loadActiveAlerts();
    const intervalId = window.setInterval(loadActiveAlerts, 10000);

    return () => {
      mounted = false;
      window.clearInterval(intervalId);
    };
  }, []);

  const menuItems: MenuItem[] = [
    {
      path: "/manager/dashboard",
      label: "Dashboard",
      icon: LayoutDashboard,
    },
    {
      path: "/manager/history",
      label: "Histórico de Ocupação",
      icon: BarChart3,
    },
    {
      path: "/manager/subscriptions",
      label: "Subscrições",
      icon: CreditCard,
    },
    {
      path: "/manager/authorizedClients",
      label: "Acesso Privado",
      icon: Lock,
      privateOnly: true,
    },
    {
      path: "/manager/alerts",
      label: "Alertas",
      icon: BellRing,
      alertBadge: activeAlertsCount > 0,
    },
  ];

  const visibleMenuItems = menuItems.filter((item) => {
    if (item.privateOnly && !isPrivatePark) {
      return false;
    }

    return true;
  });

  return (
      <aside className="w-60 min-h-[calc(100vh-4rem)] bg-surface border-r border-border px-4 py-5">
        <nav className="space-y-2">
          {visibleMenuItems.map((item) => {
            const Icon = item.icon;
            return (
                <NavLink
                    key={item.path}
                    to={item.path}
                    className={({ isActive }) =>
                        `w-full flex items-center gap-3 px-4 py-3 rounded-lg text-sm font-semibold transition ${
                            isActive
                                ? item.alertBadge
                                    ? "bg-danger text-white shadow-sm"
                                    : "bg-primary text-white shadow-sm"
                                : item.alertBadge
                                    ? "border border-danger-border bg-danger-light text-danger hover:bg-red-100"
                                : "text-text-muted hover:bg-primary-subtle"
                        }`
                    }
                >
                  <Icon size={18} />
                  <span className="flex-1">{item.label}</span>
                  {item.alertBadge && (
                    <span
                      className={`rounded-full px-2 py-0.5 text-xs font-bold ${
                        activeAlertsCount > 0 && item.path === "/manager/alerts"
                          ? "bg-white/80 text-danger"
                          : "bg-danger text-white"
                      }`}
                    >
                      {activeAlertsCount}
                    </span>
                  )}
                </NavLink>
            );
          })}
        </nav>
      </aside>
  );
}
