"use client";

import { FormulaireMotDePasse } from "@/components/FormulaireMotDePasse";
import { EnTetePage } from "@/components/ui";

export default function SecuriteBureau() {
  return (
    <>
      <EnTetePage
        titre="Sécurité"
        sousTitre="À chaque connexion au portail du bureau, un code vous est envoyé par e-mail en plus du mot de passe."
      />
      <FormulaireMotDePasse />
    </>
  );
}
