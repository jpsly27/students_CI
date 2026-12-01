"use client";

import { CircleCheck, Hourglass, MailWarning, XCircle } from "lucide-react";
import Link from "next/link";
import { useState } from "react";
import { CarteMatricule } from "@/components/CarteMatricule";
import { useSession } from "@/components/session";
import { BadgeStatut, EnTetePage, Info, Message } from "@/components/ui";
import { api, ErreurApi } from "@/lib/api";
import { date, telephone } from "@/lib/format";
import type { Fiche } from "@/lib/types";

/** Étape suivante de l'adhésion, dite simplement. */
function EtatAdhesion({ fiche, emailConfirme }: { fiche: Fiche; emailConfirme: boolean }) {
  const [renvoi, setRenvoi] = useState<"non" | "fait" | ErreurApi>("non");

  async function renvoyer() {
    try {
      await api("/compte/email/verification", "POST");
      setRenvoi("fait");
    } catch (err) {
      setRenvoi(err as ErreurApi);
    }
  }

  if (fiche.statut === "REFUSE") {
    return (
      <section className="carte border-rouge/30">
        <div className="flex items-start gap-3">
          <XCircle className="mt-0.5 size-6 shrink-0 text-rouge" aria-hidden />
          <div>
            <h2 className="text-lg font-bold text-encre">Adhésion refusée</h2>
            <p className="mt-1 text-[15px] text-encre-douce">Motif : {fiche.motifRefus}</p>
            <p className="mt-2 text-[15px] text-encre-douce">
              Corrigez votre profil si besoin puis contactez le bureau pour qu&apos;il réexamine votre demande.
            </p>
          </div>
        </div>
      </section>
    );
  }

  if (!emailConfirme) {
    return (
      <section className="carte border-orange/40">
        <div className="flex items-start gap-3">
          <MailWarning className="mt-0.5 size-6 shrink-0 text-orange" aria-hidden />
          <div className="space-y-3">
            <div>
              <h2 className="text-lg font-bold text-encre">Confirmez votre adresse e-mail</h2>
              <p className="mt-1 text-[15px] text-encre-douce">
                Ouvrez le lien envoyé à <strong className="text-encre">{fiche.email}</strong>. Pensez à regarder dans les
                courriers indésirables.
              </p>
            </div>
            {renvoi === "fait" && <Message type="succes">Nouveau lien envoyé.</Message>}
            {renvoi instanceof ErreurApi && <Message type="erreur">{renvoi.message}</Message>}
            <button type="button" onClick={renvoyer} className="bouton-secondaire" disabled={renvoi === "fait"}>
              Renvoyer le lien
            </button>
          </div>
        </div>
      </section>
    );
  }

  return (
    <section className="carte">
      <div className="flex items-start gap-3">
        <Hourglass className="mt-0.5 size-6 shrink-0 text-orange" aria-hidden />
        <div>
          <h2 className="text-lg font-bold text-encre">Adhésion en cours de validation</h2>
          <p className="mt-1 text-[15px] text-encre-douce">
            Votre adresse est confirmée. Le bureau vérifie votre inscription : vous recevrez votre matricule par e-mail dès
            qu&apos;elle sera validée.
          </p>
        </div>
      </div>
    </section>
  );
}

export default function AccueilEspace() {
  const { moi } = useSession();
  const fiche = moi.etudiant!;

  return (
    <>
      <EnTetePage
        titre={`Bonjour ${fiche.prenoms.split(" ")[0]}`}
        sousTitre={<BadgeStatut statut={fiche.statut} libelle={fiche.statutLibelle} />}
      />
      <div className="grid gap-5 lg:grid-cols-[1.2fr_1fr]">
        <div className="space-y-5">
          {fiche.statut === "ACTIF" && fiche.matricule ? (
            <>
              <CarteMatricule
                matricule={fiche.matricule}
                nom={`${fiche.prenoms} ${fiche.nom}`}
                depuis={date(fiche.adhesionLe)}
              />
              <p className="flex items-start gap-2 text-[15px] text-encre-douce">
                <CircleCheck className="mt-0.5 size-5 shrink-0 text-primaire" aria-hidden />
                Votre matricule vous sera demandé pour les cotisations et toutes les activités de l&apos;association. Il sert
                aussi d&apos;identifiant de connexion.
              </p>
            </>
          ) : (
            <EtatAdhesion fiche={fiche} emailConfirme={moi.compte.emailConfirme} />
          )}
          <Link href="/espace/cotisations" className="carte block transition-colors hover:border-primaire">
            <h2 className="text-lg font-bold text-encre">Mes cotisations</h2>
            <p className="mt-1 text-[15px] text-encre-douce">
              Payez par mobile money, déclarez votre paiement et suivez vos reçus.
            </p>
            <span className="mt-3 inline-block text-sm font-semibold text-primaire">Voir mes cotisations →</span>
          </Link>
        </div>
        <section className="carte">
          <div className="flex items-center justify-between gap-3">
            <h2 className="text-lg font-bold text-encre">Mon profil</h2>
            <Link href="/espace/profil" className="lien text-sm">
              Modifier
            </Link>
          </div>
          <dl className="mt-4 grid gap-4">
            <Info libelle="Établissement">{fiche.etablissement}</Info>
            <Info libelle="Filière et niveau">
              {fiche.filiere} · {fiche.niveauLibelle}
            </Info>
            <Info libelle="Ville">{fiche.ville}</Info>
            <Info libelle="Téléphone">{telephone(fiche.telephone)}</Info>
            <Info libelle="E-mail">{fiche.email}</Info>
          </dl>
        </section>
      </div>
    </>
  );
}
