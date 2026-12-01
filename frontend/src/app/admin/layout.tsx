"use client";

import { BookOpen, KeyRound, LayoutDashboard, Landmark, ReceiptText, UsersRound, Wallet } from "lucide-react";
import type { ReactNode } from "react";
import { Espace, type EntreeNavigation } from "@/components/Espace";
import { GardeSession } from "@/components/session";
import type { Moi } from "@/lib/types";

function navigation(moi: Moi): EntreeNavigation[] {
  const entrees: EntreeNavigation[] = [
    { href: "/admin", libelle: "Accueil", icone: LayoutDashboard, exact: true },
    { href: "/admin/etudiants", libelle: "Étudiants", icone: UsersRound },
  ];
  if (moi.bureau?.permissions.includes("CONSULTER_COTISATIONS")) {
    entrees.push({ href: "/admin/cotisations", libelle: "Cotisations", icone: Wallet });
    entrees.push({ href: "/admin/paiements", libelle: "Paiements", icone: ReceiptText });
  }
  entrees.push({ href: "/admin/bureau", libelle: "Bureau", icone: Landmark });
  if (moi.bureau?.permissions.includes("CONSULTER_JOURNAL")) {
    entrees.push({ href: "/admin/journal", libelle: "Journal", icone: BookOpen });
  }
  entrees.push({ href: "/admin/securite", libelle: "Sécurité", icone: KeyRound });
  return entrees;
}

// Portail du bureau : session avec le code de connexion. Sans rôle (ou sans code), retour à l'espace étudiant.
export default function LayoutAdmin({ children }: { children: ReactNode }) {
  return (
    <GardeSession accepter={(moi) => (moi.bureau ? null : moi.etudiant ? "/espace" : "/connexion")}>
      {({ moi, deconnecter }) => (
        <Espace
          navigation={navigation(moi)}
          sousTitre={`Bureau · ${moi.bureau!.libelle}`}
          nom={moi.compte.nom}
          autreEspace={moi.etudiant ? { href: "/espace", libelle: "Mon espace membre" } : undefined}
          onDeconnexion={deconnecter}
        >
          {children}
        </Espace>
      )}
    </GardeSession>
  );
}
