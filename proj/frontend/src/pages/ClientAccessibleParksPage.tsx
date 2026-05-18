import { Lock } from "lucide-react";
import AccessibleParksList from "../components/AccessibleParksList";

export default function ClientAccessibleParksPage() {


  return (
      <main className="mx-auto flex w-full max-w-5xl flex-1 flex-col gap-8 p-6">
        <header className="rounded-2xl border border-gray-200 bg-white p-6 shadow-sm">
          <div className="flex items-center gap-4">
            <div className="flex h-14 w-14 items-center justify-center rounded-2xl bg-emerald-100">
              <Lock className="h-7 w-7 text-emerald-700" />
            </div>

            <div>
              <h1 className="text-2xl font-bold text-emerald-900">
                Acessos Privados
              </h1>
            </div>
          </div>
        </header>

        <section>
          <AccessibleParksList />
        </section>
      </main>
  );
}