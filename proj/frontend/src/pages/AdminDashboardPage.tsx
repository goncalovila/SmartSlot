import { useState } from "react";
import { useNavigate } from "react-router-dom";

import InviteCard from "../components/InviteCard";
import SendInviteModal from "../components/SendInviteModal";
import Navbar from "../layouts/Navbar";
import AdminParkList from "../components/AdminParkList.tsx";

export default function AdminDashboardPage() {
  const navigate = useNavigate();
  const [isInviteModalOpen, setIsInviteModalOpen] = useState(false);

  function handleViewInvites() {
    navigate("/invitesPage")
  }

  function handleOpenInviteModal() {
    setIsInviteModalOpen(true);
  }

  function handleCloseInviteModal() {
    setIsInviteModalOpen(false);
  }

  return (
    <div className="min-h-screen bg-bg">
      <Navbar role="ADMIN" />

      <main className="p-6 space-y-6">
        <InviteCard
          onViewInvites={handleViewInvites}
          onSendInvite={handleOpenInviteModal}
        />

        <AdminParkList />
      </main>

      <SendInviteModal
        isOpen={isInviteModalOpen}
        onClose={handleCloseInviteModal}
      />
    </div>
  );
}