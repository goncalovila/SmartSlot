import { Lock, User } from "lucide-react";
import { useEffect, useState } from "react";

export type ManagerAccountData = {
  name: string;
  email: string;
  password: string;
};

type ManagerAccountFormProps = {
  onChange: (data: ManagerAccountData | null) => void;
};

export default function ManagerAccountForm({
  onChange,
}: ManagerAccountFormProps) {
  const [name, setName] = useState("");
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [confirmPassword, setConfirmPassword] = useState("");

  const passwordsMatch = password === confirmPassword;

  useEffect(() => {
    if (
      name &&
      email &&
      password &&
      confirmPassword &&
      passwordsMatch
    ) {
      onChange({
        name,
        email,
        password,
      });
    } else {
      onChange(null);
    }
  }, [
    name,
    email,
    password,
    confirmPassword,
    passwordsMatch,
    onChange,
  ]);

  return (
    <section className="w-full rounded-2xl bg-gray-50 p-8">
      <h2 className="mb-8 text-2xl font-semibold text-emerald-700">
        Dados do Gestor
      </h2>

      <div className="grid grid-cols-1 gap-6 md:grid-cols-2">
        <div>
          <label className="mb-3 block font-semibold text-slate-700">
            Nome *
          </label>

          <div className="flex items-center rounded-xl border border-slate-300 bg-white px-4 focus-within:border-emerald-600">
            <User className="mr-4 h-6 w-6 text-slate-400" />

            <input
              type="text"
              value={name}
              onChange={(e) => setName(e.target.value)}
              placeholder="Ex: João Silva"
              className="h-14 w-full bg-transparent text-lg outline-none placeholder:text-gray-400"
              required
            />
          </div>
        </div>

        <div>
          <label className="mb-3 block font-semibold text-slate-700">
            Email *
          </label>

          <div className="flex items-center rounded-xl border border-slate-300 bg-white px-4 focus-within:border-emerald-600">
            <User className="mr-4 h-6 w-6 text-slate-400" />

            <input
              type="email"
              value={email}
              onChange={(e) => setEmail(e.target.value)}
              placeholder="exemplo@email.com"
              className="h-14 w-full bg-transparent text-lg outline-none placeholder:text-gray-400"
              required
            />
          </div>
        </div>

        <div>
          <label className="mb-3 block font-semibold text-slate-700">
            Password *
          </label>

          <div className="flex items-center rounded-xl border border-slate-300 bg-white px-4 focus-within:border-emerald-600">
            <Lock className="mr-4 h-6 w-6 text-slate-400" />

            <input
              type="password"
              value={password}
              onChange={(e) => setPassword(e.target.value)}
              placeholder="••••••••"
              className="h-14 w-full bg-transparent text-lg outline-none placeholder:text-gray-400"
              required
            />
          </div>
        </div>

        <div>
          <label className="mb-3 block font-semibold text-slate-700">
            Confirmar Password *
          </label>

          <div className="flex items-center rounded-xl border border-slate-300 bg-white px-4 focus-within:border-emerald-600">
            <Lock className="mr-4 h-6 w-6 text-slate-400" />

            <input
              type="password"
              value={confirmPassword}
              onChange={(e) => setConfirmPassword(e.target.value)}
              placeholder="••••••••"
              className="h-14 w-full bg-transparent text-lg outline-none placeholder:text-gray-400"
              required
            />
          </div>

          {confirmPassword && !passwordsMatch && (
            <p className="mt-2 text-sm text-red-500">
              As passwords não coincidem.
            </p>
          )}
        </div>
      </div>
    </section>
  );
}