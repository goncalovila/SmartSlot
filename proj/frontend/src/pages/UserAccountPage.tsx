import { useEffect, useState } from "react";

import UserInfoNavbar from "../layouts/UserInfoNavbar";
import UserAccountInfo from "../components/UserAccountInfo";
import DeleteAccountSection from "../components/DeleteAccountCard";
import ClientVehiclesCard from "../components/ClientVehiclesCard";
import ManagerParkConfigCard from "../components/ManagerParkConfigCard";

import { getUserProfile, type UserResponseDTO } from "../services/userService";


export default function UserAccountPage() {
  const [user, setUser] = useState<UserResponseDTO | null>(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    async function loadUser() {
      try {
        const data = await getUserProfile();
        setUser(data as UserResponseDTO);
      } finally {
        setLoading(false);
      }
    }

    loadUser();
  }, []);

  if (loading) {
    return (
      <div className="min-h-screen bg-bg">
        <UserInfoNavbar />

        <main className="flex-1 p-6">
          <div className="mx-auto max-w-7xl">
            <p className="font-semibold text-text-subtle">
              A carregar informação da conta...
            </p>
          </div>
        </main>
      </div>
    );
  }

  if (!user) {
    return (
      <div className="min-h-screen bg-bg">
        <UserInfoNavbar />

        <main className="flex-1 p-6">
          <div className="mx-auto max-w-7xl">
            <p className="font-semibold text-red-500">
              Não foi possível carregar o utilizador.
            </p>
          </div>
        </main>
      </div>
    );
  }

  return (
    <div className="min-h-screen bg-bg">
      <UserInfoNavbar />

      <main className="flex-1 p-6 space-y-6">
        <div className="mx-auto max-w-7xl space-y-6">
          <UserAccountInfo user={user} setUser={setUser}/>

          {user?.role === "CLIENT" && <ClientVehiclesCard />}

          {user?.role === "MANAGER" && <ManagerParkConfigCard />}

          <DeleteAccountSection />
        </div>
      </main>
    </div>
  );
}
