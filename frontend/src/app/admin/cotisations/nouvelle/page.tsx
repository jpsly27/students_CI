"use client";

import { ArrowLeft } from "lucide-react";
import Link from "next/link";
import { EnTetePage } from "@/components/ui";
import { FormulaireCotisation } from "../FormulaireCotisation";

export default function NouvelleCotisation() {
  return (
    <>
      <Link href="/admin/cotisations" className="lien mb-4 inline-flex items-center gap-1 text-sm">
        <ArrowLeft className="size-4" aria-hidden /> Cotisations
      </Link>
      <EnTetePage titre="Nouvelle cotisation" sousTitre="Elle apparaît aussitôt dans l'espace des membres concernés." />
      <FormulaireCotisation />
    </>
  );
}
