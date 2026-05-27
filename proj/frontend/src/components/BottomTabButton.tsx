import type { ReactNode } from "react";

type BottomTabButtonProps = {
  active: boolean;
  onClick: () => void;
  icon: ReactNode;
  label: string;
  badge?: number;
};

export default function BottomTabButton({
  active,
  onClick,
  icon,
  label,
  badge,
}: BottomTabButtonProps) {
  return (
    <button
      type="button"
      onClick={onClick}
      aria-pressed={active}
      className={`flex flex-1 flex-col items-center justify-center gap-1 py-2.5 text-xs font-semibold transition ${
        active ? "text-primary" : "text-text-muted"
      }`}
    >
      <span className="relative">
        {icon}
        {badge != null && badge > 0 && (
          <span className="absolute -top-1 -right-2 min-w-[16px] h-4 rounded-full bg-danger text-white text-[10px] font-bold flex items-center justify-center px-1">
            {badge}
          </span>
        )}
      </span>
      {label}
    </button>
  );
}
