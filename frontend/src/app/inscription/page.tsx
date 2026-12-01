import type { Metadata } from "next";
import { CadrePublic } from "@/components/CadrePublic";
import { FormulaireInscription } from "./FormulaireInscription";

export const metadata: Metadata = { title: "Créer mon compte" };

export default function PageInscription() {
  return (
    <CadrePublic large>
      <h1 className="text-2xl font-extrabold text-encre sm:text-3xl">Créer mon compte</h1>
      <p className="mt-1 text-[15px] text-encre-douce">
        Votre matricule vous sera attribué une fois votre adresse confirmée et votre adhésion validée.
      </p>
      <div className="mt-6">
        <FormulaireInscription />
      </div>
    </CadrePublic>
  );
}
