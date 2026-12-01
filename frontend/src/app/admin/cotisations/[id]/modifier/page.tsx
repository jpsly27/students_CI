"use client";

import { ArrowLeft } from "lucide-react";
import Link from "next/link";
import { useParams } from "next/navigation";
import { EnTetePage, Message, Squelette } from "@/components/ui";
import type { FicheCotisation } from "@/lib/types";
import { useDonnees } from "@/lib/useDonnees";
import { FormulaireCotisation } from "../../FormulaireCotisation";

export default function ModifierCotisation() {
  const { id } = useParams<{ id: string }>();
  const { donnees: fiche, erreur } = useDonnees<FicheCotisation>(`/admin/cotisations/${id}`);

  if (erreur) return <Message type="erreur">{erreur.message}</Message>;
  if (!fiche) return <Squelette lignes={6} />;
  // Engagée : au moins un paiement validé ou en attente (les rejetés ne comptent pas).
  const engagee = fiche.totaux.encaisse > 0 || fiche.totaux.paiementsEnAttente > 0;

  return (
    <>
      <Link href={`/admin/cotisations/${id}`} className="lien mb-4 inline-flex items-center gap-1 text-sm">
        <ArrowLeft className="size-4" aria-hidden /> {fiche.cotisation.libelle}
      </Link>
      <EnTetePage titre="Modifier la cotisation" />
      <FormulaireCotisation cotisation={fiche.cotisation} engagee={engagee} />
    </>
  );
}
