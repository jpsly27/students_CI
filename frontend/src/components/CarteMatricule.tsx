"use client";

import { Check, Copy } from "lucide-react";
import { useState } from "react";
import { Embleme } from "./Logo";

/** Carte de membre : le matricule en grand, copiable d'un geste (cotisations, formulaires). */
export function CarteMatricule({ matricule, nom, depuis }: { matricule: string; nom: string; depuis: string }) {
  const [copie, setCopie] = useState(false);

  async function copier() {
    try {
      await navigator.clipboard.writeText(matricule);
      setCopie(true);
      setTimeout(() => setCopie(false), 2000);
    } catch {
      // Presse-papiers refusé : le matricule reste sélectionnable à la main.
    }
  }

  return (
    <section
      aria-label="Ma carte de membre"
      className="relative overflow-hidden rounded-2xl bg-primaire p-6 text-white shadow-sm sm:p-7"
    >
      <div className="absolute inset-y-0 right-0 flex w-3" aria-hidden>
        <span className="flex-1 bg-orange" />
        <span className="flex-1 bg-white" />
        <span className="flex-1 bg-[#3fb07a]" />
      </div>
      <div className="flex items-center gap-3">
        <Embleme className="size-8" />
        <p className="text-sm font-semibold text-white/80">Carte de membre</p>
      </div>
      <p className="mt-6 text-[13px] font-semibold uppercase tracking-wide text-white/70">Matricule</p>
      <div className="mt-1 flex flex-wrap items-center gap-3">
        <p className="select-all font-mono text-[26px] font-bold tracking-wider sm:text-3xl">{matricule}</p>
        <button
          type="button"
          onClick={copier}
          className="inline-flex min-h-10 items-center gap-1.5 rounded-lg bg-white/15 px-3 text-sm font-semibold hover:bg-white/25"
        >
          {copie ? <Check className="size-4" aria-hidden /> : <Copy className="size-4" aria-hidden />}
          {copie ? "Copié" : "Copier"}
        </button>
      </div>
      <div className="mt-6 flex flex-wrap justify-between gap-2 text-sm">
        <span className="font-semibold">{nom}</span>
        <span className="text-white/75">Membre depuis le {depuis}</span>
      </div>
    </section>
  );
}
