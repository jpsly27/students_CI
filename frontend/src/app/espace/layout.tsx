"use client";

import { House, KeyRound, UserRound, Wallet } from "lucide-react";
import type { ReactNode } from "react";
import { Espace, type EntreeNavigation } from "@/components/Espace";
import { GardeSession } from "@/components/session";

const NAVIGATION: EntreeNavigation[] = [
  { href: "/espace", libelle: "Accueil", icone: House, exact: true },
  { href: "/espace/cotisations", libelle: "Cotisations", icone: Wallet },
  { href: "/espace/profil", libelle: "Mon profil", icone: UserRound },
  { href: "/espace/securite", libelle: "Sécurité", icone: KeyRound },
];

// Espace de l'étudiant : un compte d'administration sans fiche d'adhérent va au portail du bureau.
export default function LayoutEspace({ children }: { children: ReactNode }) {
  return (
    <GardeSession accepter={(moi) => (moi.etudiant ? null : "/admin")}>
      {({ moi, deconnecter }) => (
        <Espace
          navigation={NAVIGATION}
          sousTitre="Espace membre"
          nom={moi.compte.nom}
          autreEspace={moi.bureau ? { href: "/admin", libelle: "Portail du bureau" } : undefined}
          onDeconnexion={deconnecter}
        >
          {children}
        </Espace>
      )}
    </GardeSession>
  );
}
