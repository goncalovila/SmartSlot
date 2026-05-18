import { ArrowLeft, LogOut } from "lucide-react";
import { useNavigate, useOutletContext } from "react-router-dom";


import { logoutUser } from "../services/authService";
import type { AuthUser } from "../routes/ProtectedRoute";

export default function UserInfoNavbar() {
  const user = useOutletContext<AuthUser>();
  const navigate = useNavigate();

  async function handleLogout() {
    await logoutUser();

    navigate("/", {
      replace: true,
    });
  }

  function handleGoBack() {
    if(user.authorities.includes("ROLE_CLIENT")){
      navigate("/");
    }else{
      navigate("/manager/dashboard");
    }
  }

  return (
    <header className="h-16 bg-surface border-b border-border px-8 flex items-center justify-between">
      {/* Left Side */}
      <div className="flex items-center gap-5">
        <button
          type="button"
          onClick={handleGoBack}
          className="text-text hover:text-primary transition"
        >
          <ArrowLeft size={25} strokeWidth={2.2} />
        </button>

        <div>
          <h1 className="text-xl font-bold text-primary leading-none">
            Informações da Conta
          </h1>
        </div>
      </div>

      {/* Right Side */}
      <button
        type="button"
        onClick={handleLogout}
        className="flex items-center gap-3 text-red-600 font-semibold text-xl hover:text-red-700 transition"
      >
        <LogOut size={20} />
        <span>Sair</span>
      </button>
    </header>
  );
}