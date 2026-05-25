import { useState } from "react";
import {
  User,
  Mail,
  Pencil,
  Check,
  X,
  Lock,
} from "lucide-react";

import {
  updateUserProfile,
  type UserResponseDTO,
  type UpdateUserDTO,
} from "../services/userService";
import ChangePasswordModal from "./ChangePasswordModal";
import { logoutUser } from "../services/authService";

type UserAccountFormData = {
  name: string;
  email: string;
};

type UserAccountInfoProps = {
  user: UserResponseDTO;
  setUser: React.Dispatch<React.SetStateAction<UserResponseDTO | null>>;
};

export default function UserAccountInfo({ user, setUser }: UserAccountInfoProps) {

  const [editingField, setEditingField] = useState<"name" | "email" | null>(null);
  const [isPasswordModalOpen, setIsPasswordModalOpen] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [formData, setFormData] = useState<UserAccountFormData>({
    name: user.name,
    email: user.email,
  });

  const [saving, setSaving] = useState(false);
  
  async function logoutAndRedirect() {
    try {
      await logoutUser();
    } finally {
      setUser(null);
      window.dispatchEvent(new Event("authChanged"));
      window.location.href = "/login";
    }
  }

  async function handleSave() {
    if (!user) return;

    const trimmedName = formData.name.trim();
    const trimmedEmail = formData.email.trim();

    const nameChanged = trimmedName !== user.name;
    const emailChanged = trimmedEmail !== user.email;

    if (!nameChanged && !emailChanged) {
      setEditingField(null);
      return;
    }

    const updateData: UpdateUserDTO = {};

    if (nameChanged) {
      updateData.name = trimmedName;
    }

    if (emailChanged) {
      updateData.email = trimmedEmail;
    }

    try {
      setSaving(true);
      setError(null);

      const updatedUser = await updateUserProfile(updateData);

      if (emailChanged) {
        await logoutAndRedirect();
        return;
      }

      setUser(updatedUser);
      setFormData({
        name: updatedUser.name,
        email: updatedUser.email,
      });
      setEditingField(null);

      window.dispatchEvent(
        new CustomEvent("authChanged", {
          detail: {
            ...user,
            name: updatedUser.name,
            email: updatedUser.email,
          },
        })
      );
    } catch (error) {
      if (error instanceof Error) {
        setError(error.message);
      } else {
        setError("Não foi possível atualizar os dados da conta.");
      }
    } finally {
      setSaving(false);
    }
  }

  function handleCancel() {
    if (!user) return;

    setFormData({
      name: user.name,
      email: user.email,
    });

    setEditingField(null);
  }

  if (!user) {
    return (
      <div className="rounded-2xl bg-white p-8 shadow-sm">
        <p className="text-red-500">Não foi possível carregar os dados da conta.</p>
      </div>
    );
  }

  return (
    <section className="rounded-2xl bg-white p-8 shadow-sm">
      <div className="mb-8 flex items-center gap-3">
        <User className="h-7 w-7 text-emerald-700" />
        <h2 className="text-2xl font-bold text-emerald-700">
          Informações da Conta
        </h2>
      </div>
      
      {error && (
        <div className="mb-6 rounded-xl border border-red-200 bg-red-50 px-4 py-3 text-red-700">
          {error}
        </div>
      )}

      <div className="grid grid-cols-1 gap-10 lg:grid-cols-2">
        <AccountField
          label="Nome"
          icon={<User className="h-5 w-5 text-gray-400" />}
          value={formData.name}
          isEditing={editingField === "name"}
          disabled={saving}
          onEdit={() => setEditingField("name")}
          onChange={(value) =>
            setFormData((prev) => ({ ...prev, name: value }))
          }
          onSave={handleSave}
          onCancel={handleCancel}
        />

        <AccountField
          label="Email"
          icon={<Mail className="h-5 w-5 text-gray-400" />}
          value={formData.email}
          isEditing={editingField === "email"}
          disabled={saving}
          onEdit={() => setEditingField("email")}
          onChange={(value) =>
            setFormData((prev) => ({ ...prev, email: value }))
          }
          onSave={handleSave}
          onCancel={handleCancel}
        />
      </div>

      <div className="mt-10">
        <button
          type="button"
          onClick={() => setIsPasswordModalOpen(true)}
          className="flex items-center gap-2 rounded-xl bg-emerald-700 px-5 py-3 font-semibold text-white transition hover:bg-emerald-800"
        >
          <Lock className="h-5 w-5" />
          Alterar password
        </button>

        <ChangePasswordModal
          isOpen={isPasswordModalOpen}
          onClose={() => setIsPasswordModalOpen(false)}
          onPasswordChanged={logoutAndRedirect}
        />
      </div>
    </section>
  );
}

type AccountFieldProps = {
  label: string;
  value: string;
  icon: React.ReactNode;
  isEditing: boolean;
  disabled?: boolean;
  onEdit: () => void;
  onChange: (value: string) => void;
  onSave: () => void;
  onCancel: () => void;
};

function AccountField({
  label,
  value,
  icon,
  isEditing,
  disabled,
  onEdit,
  onChange,
  onSave,
  onCancel,
}: AccountFieldProps) {
  return (
    <div>
      <p className="mb-2 text-lg font-semibold text-gray-500">{label}</p>

      {isEditing ? (
        <div className="flex items-center gap-3">
          <input
            value={value}
            disabled={disabled}
            onChange={(e) => onChange(e.target.value)}
            className="w-full rounded-xl border border-gray-300 px-5 py-4 text-xl font-bold text-gray-900 outline-none focus:border-emerald-700"
          />

          <button
            type="button"
            disabled={disabled}
            onClick={onSave}
            className="rounded-xl bg-emerald-700 p-4 text-white transition hover:bg-emerald-800 disabled:opacity-50"
          >
            <Check className="h-6 w-6" />
          </button>

          <button
            type="button"
            disabled={disabled}
            onClick={onCancel}
            className="rounded-xl bg-gray-200 p-4 text-gray-700 transition hover:bg-gray-300 disabled:opacity-50"
          >
            <X className="h-6 w-6" />
          </button>
        </div>
      ) : (
        <div className="flex items-center justify-between gap-4">
          <div className="flex items-center gap-3">
            {icon}
            <span className="text-xl font-bold text-gray-900">{value}</span>
          </div>

          <button
            type="button"
            onClick={onEdit}
            className="text-gray-600 transition hover:text-emerald-700"
          >
            <Pencil className="h-6 w-6" />
          </button>
        </div>
      )}
    </div>
  );
}