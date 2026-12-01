"use client";

import { FormulaireMotDePasse } from "@/components/FormulaireMotDePasse";
import { EnTetePage } from "@/components/ui";

export default function Securite() {
  return (
    <>
      <EnTetePage titre="Sécurité" sousTitre="Changez votre mot de passe." />
      <FormulaireMotDePasse />
    </>
  );
}
