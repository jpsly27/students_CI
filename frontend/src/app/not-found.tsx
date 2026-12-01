import Link from "next/link";
import { CadrePublic } from "@/components/CadrePublic";

export default function PageIntrouvable() {
  return (
    <CadrePublic>
      <div className="carte space-y-4 text-center">
        <h1 className="text-2xl font-extrabold text-encre">Page introuvable</h1>
        <p className="text-[15px] text-encre-douce">Cette adresse ne correspond à aucune page du portail.</p>
        <Link href="/" className="bouton-primaire">
          Retour à l&apos;accueil
        </Link>
      </div>
    </CadrePublic>
  );
}
