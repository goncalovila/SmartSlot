import {Navigate, Route, Routes} from "react-router-dom";
import LoginPage from "../pages/LoginPage.tsx";
import ClientDashboardPage from "../pages/ClientDashboardPage.tsx";
import ProtectedRoute from "./ProtectedRoute.tsx";
import ManagerOccupancyHistoryPage from "../pages/ManagerOccupancyHistoryPage.tsx";
import RegisterPage from "../pages/RegisterPage.tsx";
import AdminDashboardPage from "../pages/AdminDashboardPage.tsx";
import InvitesPage from "../pages/InvitesPage.tsx";
import ManagerParkTokenRoute from "./ManagerParkTokenRoute.tsx";
import CreateManagerParkPage from "../pages/CreateManagerParkPage.tsx";
import ClientSubscriptionsPage from "../pages/ClientSubscriptionsPage.tsx";
import ManagerSubscriptionsPage from "../pages/ManagerSubscriptionsPage.tsx";
import ManagerDashboardPage from "../pages/ManagerDashboardPage.tsx";
import ManagerLayout from "../layouts/ManagerLayout.tsx";
import UserAccountPage from "../pages/UserAccountPage.tsx";
import ManagerAuthorizedClientsPage from "../pages/ManagerAuthorizedClientsPage.tsx";
import ClientAccessibleParksPage from "../pages/ClientAccessibleParksPage.tsx";
import ManagerAlertsPage from "../pages/ManagerAlertsPage.tsx";
import ClientLayout from "../layouts/ClientLayout.tsx";

export default function AppRoutes() {
    return (
        <Routes>

            <Route path="/login"  element={<LoginPage />} />
            <Route path="/register" element={<RegisterPage />} />

            <Route element={<ProtectedRoute allowedRoles={["MANAGER"]} />}>
                <Route path="/manager" element={<ManagerLayout />}>
                    <Route index element={<Navigate to="dashboard" replace />} />
                    <Route path="dashboard" element={<ManagerDashboardPage />} />
                    <Route path="history" element={<ManagerOccupancyHistoryPage />} />
                    <Route path="subscriptions" element={<ManagerSubscriptionsPage />} />
                    <Route path="authorizedClients" element={<ManagerAuthorizedClientsPage />} />
                    <Route path="alerts" element={<ManagerAlertsPage />} />
                </Route>
                <Route path="/managerOccupancyHistory" element={<Navigate to="/manager/history" replace />} />
            </Route>

            <Route element={<ClientLayout />}>
                <Route path="/" element={<ClientDashboardPage />} />

                <Route path="/client" element={<ProtectedRoute allowedRoles={["CLIENT"]} />}>
                    <Route path="private/parks" element={<ClientAccessibleParksPage />} />
                    <Route path="subscriptions" element={<ClientSubscriptionsPage />} />
                </Route>
            </Route>

            <Route element={<ProtectedRoute allowedRoles={["ADMIN"]} />}>
                <Route path="/adminPage" element={<AdminDashboardPage />} />
                <Route path="/invitesPage" element={<InvitesPage />} />
            </Route>

            <Route element={<ManagerParkTokenRoute />}>
                <Route path="/createManagerPark" element={<CreateManagerParkPage />} />
            </Route>

            <Route element={<ProtectedRoute allowedRoles={["MANAGER", "CLIENT"]} />}>
                <Route path="/userAccount" element={<UserAccountPage />} />
            </Route>

            <Route path="*" element={<Navigate to="/" replace />} />
        </Routes>
    );
}
