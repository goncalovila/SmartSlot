import AppRoutes from "./routes";
import AppShell from "./app/AppShell";
import { useIsMobile } from "./hooks/useIsMobile";

export default function App() {
  const isMobile = useIsMobile();
  if (isMobile) return <AppShell />;
  return <AppRoutes />;
}
