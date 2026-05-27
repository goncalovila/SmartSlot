import { MapPin } from "lucide-react";

type MobileTopBarProps = {
  displayName?: string;
};

export default function MobileTopBar({ displayName }: MobileTopBarProps) {
  return (
    <header className="bg-surface border-b border-border shrink-0">
      <div className="flex items-center justify-between px-4 py-3.5">
        <div className="flex items-center gap-2">
          <div className="w-8 h-8 rounded-lg bg-primary flex items-center justify-center text-white">
            <MapPin size={16} />
          </div>
          <span className="text-base font-semibold text-primary">SmartSlot</span>
        </div>
        {displayName && (
          <span className="text-sm font-semibold text-text truncate max-w-[160px]">
            {displayName}
          </span>
        )}
      </div>
    </header>
  );
}
