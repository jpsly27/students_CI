import type { Metadata } from "next";
import { Suspense } from "react";
import { CadrePublic } from "@/components/CadrePublic";
import { Squelette } from "@/components/ui";
import { FormulaireConnexion } from "./FormulaireConnexion";

export const metadata: Metadata = { title: "Connexion" };

export default function PageConnexion() {
  return (
    <CadrePublic>
      <Suspense fallback={<Squelette lignes={3} />}>
        <FormulaireConnexion />
      </Suspense>
    </CadrePublic>
  );
}
