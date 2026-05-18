import { Outlet, useOutletContext } from "react-router-dom";
import Navbar from "./Navbar";
import ManagerSidebar from "./ManagerSidebar";
import type { AuthUser } from "../routes/ProtectedRoute.tsx";

export default function ManagerLayout() {
    const user = useOutletContext<AuthUser>();

    return (
        <div className="flex flex-col h-screen">
            <Navbar
                role="MANAGER"
                parkName={user?.park?.name}
                userEmail={user?.email}
            />
            <div className="flex flex-1 overflow-hidden">
                <ManagerSidebar
                    isPrivatePark={user.park?.visibility === "PRIVATE"}
                    parkId={user?.park?.id}
                />
                <main className="flex-1 overflow-y-auto p-6 bg-bg">
                    {user?.park ? (
                        <Outlet context={user} />
                    ) : (
                        <div className="flex items-center justify-center h-full text-text-subtle">
                            Crie um estacionamento para ver os detalhes.
                        </div>
                    )}
                </main>
            </div>
        </div>
    );
}
