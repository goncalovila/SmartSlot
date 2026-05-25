import { useState } from "react";
import { Eye, EyeOff, Lock, Mail, UserPlus, User } from "lucide-react";
import { useNavigate } from "react-router-dom";
import { loginUser, registerUser } from "../services/authService";
import * as React from "react";

export default function RegisterSection() {
  const navigate = useNavigate();
  const [name, setName] = useState("");
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [confirmPassword, setConfirmPassword] = useState("");
  const [showPassword, setShowPassword] = useState(false);
  const [showConfirmPassword, setShowConfirmPassword] = useState(false);
  const [error, setError] = useState<string | null>(null);

  async function handleSubmit(event: React.SyntheticEvent<HTMLFormElement>) {
    event.preventDefault();
    if (password !== confirmPassword) {
      setError("As palavras-passe não coincidem");
      return;
    }
    try {
      setError(null);
      await registerUser({ name, email, password });

      await loginUser({
        email,
        password,
      });

      navigate("/");
    } catch (error){
      if (error instanceof Error) {
        setError(error.message);
      } else {
        setError("Não foi possível registar a conta");
      }
    }
  }

  return (
    <div className="card-auth">
      <div className="flex justify-center mb-8">
        <div className="card-auth__icon">
          <UserPlus size={40} />
        </div>
      </div>

      <h1 className="text-3xl font-bold text-primary text-center mb-10">
        Registar Conta
      </h1>

      <form onSubmit={handleSubmit} className="space-y-5">
        {error && (
          <div className="error-banner">
            <span className="flex h-6 w-6 items-center justify-center rounded-full border border-danger text-sm font-bold">
              !
            </span>
            <p className="text-base font-semibold">{error}</p>
          </div>
        )}

        <div>
          <label className="field-label">Nome</label>
          <div className="input-field">
            <User className="text-gray-400" size={24} />
            <input
              type="text"
              value={name}
              onChange={(e) => setName(e.target.value)}
              placeholder="O seu nome"
              required
            />
          </div>
        </div>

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

        <div>
          <label className="field-label">Confirmar palavra-passe</label>
          <div className="input-field">
            <Lock className="text-gray-400" size={24} />
            <input
              type={showConfirmPassword ? "text" : "password"}
              value={confirmPassword}
              onChange={(e) => setConfirmPassword(e.target.value)}
              placeholder="••••••••"
              required
            />
            <button
              type="button"
              onClick={() => setShowConfirmPassword(!showConfirmPassword)}
              className="text-gray-400 hover:text-primary transition"
            >
              {showConfirmPassword ? <EyeOff size={22} /> : <Eye size={22} />}
            </button>
          </div>
        </div>

        <button type="submit" className="btn-primary">
          Registar conta
        </button>
      </form>

      <button
        type="button"
        onClick={() => navigate("/login")}
        className="btn-ghost mt-8"
      >
        Voltar
      </button>
    </div>
  );
}
