"use client";

import Link from "next/link";
import { useParams } from "next/navigation";
import { useEffect, useRef, useState } from "react";
import { CadrePublic } from "@/components/CadrePublic";
import { Message, Squelette } from "@/components/ui";
import { api, ErreurApi } from "@/lib/api";
import { viderCacheDonnees } from "@/lib/useDonnees";

/** Lien reçu par e-mail : la confirmation part à l'ouverture de la page. */
export default function ConfirmerEmail() {
  const { code } = useParams<{ code: string }>();
  const [etat, setEtat] = useState<"envoi" | "fait" | ErreurApi>("envoi");
  // Un seul envoi par code, même si l'effet est rejoué (mode strict de React en développement).
  const envoye = useRef<string | null>(null);

  useEffect(() => {
    if (envoye.current === code) return;
    envoye.current = code;
    api("/auth/email/verify", "POST", { code: decodeURIComponent(code) }).then(
      () => {
        viderCacheDonnees();
        setEtat("fait");
      },
      (err: ErreurApi) => setEtat(err),
    );
  }, [code]);

  return (
    <CadrePublic>
      <div className="carte space-y-4">
        <h1 className="text-2xl font-extrabold text-encre">Confirmation de l&apos;adresse e-mail</h1>
        {etat === "envoi" && <Squelette lignes={1} />}
        {etat === "fait" && (
          <>
            <Message type="succes">Adresse confirmée. Merci !</Message>
            <Link href="/espace" className="bouton-primaire w-full">
              Aller à mon espace
            </Link>
          </>
        )}
        {etat instanceof ErreurApi && (
          <>
            <Message type="erreur">{etat.message}</Message>
            <Link href="/espace" className="lien text-sm">
              Aller à mon espace pour recevoir un nouveau lien
            </Link>
          </>
        )}
      </div>
    </CadrePublic>
  );
}
