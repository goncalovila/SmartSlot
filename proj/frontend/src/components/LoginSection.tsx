import { useState } from "react";
import { Eye, EyeOff, Lock, Mail } from "lucide-react";
import { loginUser } from "../services/authService";
import { useNavigate } from "react-router-dom";
import * as React from "react";

export default function LoginSection() {
  const navigate = useNavigate();
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [showPassword, setShowPassword] = useState(false);
  const [error, setError] = useState<string | null>(null);

  async function handleSubmit(event: React.SyntheticEvent<HTMLFormElement>) {
    event.preventDefault();
    try {
      setError(null);
      const user = await loginUser({ email, password });
      switch (user.role) {
        case "ADMIN":    navigate("/adminPage"); break;
        case "MANAGER":  navigate("/manager/dashboard"); break;
        default:         navigate("/"); break;
      }
    } catch {
      setError("Email ou palavra-passe incorretos");
    }
  }

  return (
    <div className="card-auth">
      <div className="flex justify-center mb-8">
        <div className="card-auth__icon">
          <Lock size={40} />
        </div>
      </div>

      <h1 className="text-3xl font-bold text-primary text-center mb-12">
        Iniciar Sessão
      </h1>

      <form onSubmit={handleSubmit} className="space-y-7">
        {error && (
          <div className="error-banner">
            <span className="flex h-6 w-6 items-center justify-center rounded-full border border-danger text-sm font-bold">
              !
            </span>
            <p className="text-lg font-semibold">{error}</p>
          </div>
        )}

        <div>
          <label className="field-label">Email</label>
          <div className="input-field">
            <Mail className="text-gray-400" size={24} />
            <input
              type="email"
              value={email}
              onChange={(e) => setEmail(e.target.value)}
              placeholder="seu@email.com"
              required
            />
          </div>
        </div>

        <div>
          <label className="field-label">Palavra-passe</label>
          <div className="input-field">
            <Lock className="text-gray-400" size={24} />
            <input
              type={showPassword ? "text" : "password"}
              value={password}
              onChange={(e) => setPassword(e.target.value)}
              placeholder="••••••••"
              required
            />
            <button
              type="button"
              onClick={() => setShowPassword(!showPassword)}
              className="text-gray-400 hover:text-primary transition"
            >
              {showPassword ? <EyeOff size={22} /> : <Eye size={22} />}
            </button>
          </div>
        </div>

        <button type="submit" className="btn-primary">
          Entrar
        </button>
      </form>

      <button
        type="button"
        onClick={() => navigate("/register")}
        className="btn-outline mt-8"
      >
        Registar conta
      </button>

      <button type="button" onClick={() => navigate("/")} className="btn-ghost mt-10"> 
        Voltar
      </button>
    </div>
  );
}
