import InviteList from "../components/InviteList";
import Navbar from "../layouts/Navbar";

export default function InvitesPage() {
  return (
    <div className="min-h-screen bg-gray-50">
      <Navbar role="ADMIN" />

      <main className="p-6">
        <InviteList />
      </main>
    </div>
  );
}