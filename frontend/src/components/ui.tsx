"use client";

import { CalendarCheck, CalendarX, CircleCheck, CircleDashed, Clock, CircleX, Info as IconeInfo, TriangleAlert, type LucideIcon } from "lucide-react";
import type { ReactNode } from "react";
import type { StatutAdhesion, StatutPaiement, StatutSituation } from "@/lib/types";

/** Champ de formulaire : libellé toujours visible, aide ou erreur en dessous. */
export function Champ({
  libelle,
  aide,
  erreur,
  facultatif,
  className = "",
  children,
}: {
  libelle: string;
  aide?: ReactNode;
  erreur?: string;
  facultatif?: boolean;
  className?: string;
  children: ReactNode;
}) {
  return (
    <label className={`flex min-w-0 flex-col gap-1.5 ${className}`}>
      <span className="text-sm font-semibold text-encre">
        {libelle}
        {facultatif && <span className="font-medium text-encre-douce"> (facultatif)</span>}
      </span>
      {children}
      {(erreur || aide) && (
        <span className={`text-[13px] ${erreur ? "font-semibold text-rouge" : "text-encre-douce"}`}>{erreur ?? aide}</span>
      )}
    </label>
  );
}

/** Bandeau d'information ou d'erreur, lu par les lecteurs d'écran. */
export function Message({ type = "info", children }: { type?: "info" | "erreur" | "succes" | "attente"; children: ReactNode }) {
  const styles = {
    info: "bg-primaire-doux text-primaire",
    succes: "bg-primaire-doux text-primaire",
    attente: "bg-orange-doux text-orange-encre",
    erreur: "bg-rouge-doux text-rouge",
  }[type];
  const Icone = type === "erreur" ? TriangleAlert : type === "succes" ? CircleCheck : type === "attente" ? Clock : IconeInfo;
  return (
    <div
      role={type === "erreur" ? "alert" : "status"}
      className={`flex items-start gap-2.5 rounded-xl px-4 py-3 text-sm font-semibold ${styles}`}
    >
      <Icone className="mt-0.5 size-4 shrink-0" aria-hidden />
      <div className="min-w-0">{children}</div>
    </div>
  );
}

const STATUTS: Record<StatutAdhesion, { classes: string; icone: LucideIcon }> = {
  ACTIF: { classes: "bg-primaire-doux text-primaire", icone: CircleCheck },
  EN_ATTENTE: { classes: "bg-orange-doux text-orange-encre", icone: Clock },
  REFUSE: { classes: "bg-rouge-doux text-rouge", icone: CircleX },
};

/** Statut d'adhésion : un mot, une icône, une couleur. */
export function BadgeStatut({ statut, libelle }: { statut: StatutAdhesion; libelle: string }) {
  const { classes, icone: Icone } = STATUTS[statut];
  return (
    <span className={`inline-flex items-center gap-1 rounded-full px-2.5 py-0.5 text-[13px] font-semibold ${classes}`}>
      <Icone className="size-3.5" aria-hidden />
      {libelle}
    </span>
  );
}

export function Pastille({ children, teinte = "neutre" }: { children: ReactNode; teinte?: "neutre" | "orange" | "rouge" | "vert" }) {
  const classes = {
    neutre: "bg-surface-douce text-encre-douce",
    orange: "bg-orange-doux text-orange-encre",
    rouge: "bg-rouge-doux text-rouge",
    vert: "bg-primaire-doux text-primaire",
  }[teinte];
  return <span className={`inline-flex items-center rounded-full px-2.5 py-0.5 text-[13px] font-semibold ${classes}`}>{children}</span>;
}

export function EnTetePage({ titre, sousTitre, actions }: { titre: string; sousTitre?: ReactNode; actions?: ReactNode }) {
  return (
    <div className="mb-6 flex flex-wrap items-end justify-between gap-4">
      <div className="min-w-0">
        <h1 className="text-2xl font-extrabold tracking-tight text-encre sm:text-[28px]">{titre}</h1>
        {sousTitre && <p className="mt-1 text-[15px] text-encre-douce">{sousTitre}</p>}
      </div>
      {actions && <div className="flex flex-wrap gap-2">{actions}</div>}
    </div>
  );
}

/** Blocs gris pendant le chargement. */
export function Squelette({ lignes = 3 }: { lignes?: number }) {
  return (
    <div className="space-y-3" aria-busy="true" aria-label="Chargement">
      {Array.from({ length: lignes }, (_, i) => (
        <div key={i} className="h-12 animate-pulse rounded-xl bg-surface-douce" />
      ))}
    </div>
  );
}

/** Ligne « libellé : valeur » d'une fiche. */
export function Info({ libelle, children }: { libelle: string; children: ReactNode }) {
  return (
    <div className="min-w-0">
      <dt className="text-[13px] font-semibold text-encre-douce">{libelle}</dt>
      <dd className="mt-0.5 break-words text-[15px] text-encre">{children}</dd>
    </div>
  );
}

const SITUATIONS: Record<StatutSituation, { classes: string; icone: LucideIcon }> = {
  SOLDE: { classes: "bg-primaire-doux text-primaire", icone: CircleCheck },
  EN_ATTENTE: { classes: "bg-orange-doux text-orange-encre", icone: Clock },
  A_JOUR: { classes: "bg-primaire-doux text-primaire", icone: CalendarCheck },
  EN_RETARD: { classes: "bg-rouge-doux text-rouge", icone: CalendarX },
  PARTIEL: { classes: "bg-surface-douce text-encre", icone: CircleDashed },
  NON_PAYE: { classes: "bg-rouge-doux text-rouge", icone: CircleX },
};

/** Situation d'un membre sur une cotisation : soldé, en attente de validation, partiel, non payé. */
export function BadgeSituation({ statut, libelle }: { statut: StatutSituation; libelle: string }) {
  const { classes, icone: Icone } = SITUATIONS[statut];
  return (
    <span className={`inline-flex items-center gap-1 whitespace-nowrap rounded-full px-2.5 py-0.5 text-[13px] font-semibold ${classes}`}>
      <Icone className="size-3.5" aria-hidden />
      {libelle}
    </span>
  );
}

const PAIEMENTS: Record<StatutPaiement, { classes: string; icone: LucideIcon }> = {
  DECLARE: { classes: "bg-orange-doux text-orange-encre", icone: Clock },
  VALIDE: { classes: "bg-primaire-doux text-primaire", icone: CircleCheck },
  REJETE: { classes: "bg-rouge-doux text-rouge", icone: CircleX },
};

export function BadgePaiement({ statut, libelle }: { statut: StatutPaiement; libelle: string }) {
  const { classes, icone: Icone } = PAIEMENTS[statut];
  return (
    <span className={`inline-flex items-center gap-1 whitespace-nowrap rounded-full px-2.5 py-0.5 text-[13px] font-semibold ${classes}`}>
      <Icone className="size-3.5" aria-hidden />
      {libelle}
    </span>
  );
}

/** Barre de progression d'un montant : une couleur, extrémité arrondie, valeurs écrites à côté par l'appelant. */
export function Progression({ valeur, total, libelle }: { valeur: number; total: number; libelle: string }) {
  const part = total > 0 ? Math.min(100, (valeur / total) * 100) : 0;
  return (
    <div
      className="h-2 rounded-r bg-surface-douce"
      role="progressbar"
      aria-label={libelle}
      aria-valuemin={0}
      aria-valuemax={total}
      aria-valuenow={valeur}
    >
      <div className="h-2 rounded-r bg-primaire" style={{ width: `${part}%` }} />
    </div>
  );
}
