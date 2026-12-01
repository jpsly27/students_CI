import type { Metadata } from "next";
import { Suspense } from "react";
import { CadrePublic } from "@/components/CadrePublic";
import { Squelette } from "@/components/ui";
import { FormulaireNouveauMotDePasse } from "./FormulaireNouveauMotDePasse";

export const metadata: Metadata = { title: "Nouveau mot de passe" };

export default function PageNouveauMotDePasse() {
  return (
    <CadrePublic>
      <Suspense fallback={<Squelette lignes={3} />}>
        <FormulaireNouveauMotDePasse />
      </Suspense>
    </CadrePublic>
  );
}
