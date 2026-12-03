"use client";

import { ChevronRight } from "lucide-react";
import Link from "next/link";
import { useSession } from "@/components/session";
import { BadgeSituation, EnTetePage, Message, Progression, Squelette } from "@/components/ui";
import { date, fcfa } from "@/lib/format";
import type { MaCotisation } from "@/lib/types";
import { useDonnees } from "@/lib/useDonnees";

function Carte({ m }: { m: MaCotisation }) {
  const c = m.cotisation;
  return (
    <li>
      <Link
        href={`/espace/cotisations/${c.id}`}
        className="carte flex flex-col gap-3 transition-colors hover:border-primaire"
      >
        <div className="flex items-start justify-between gap-3">
          <div className="min-w-0">
            <h3 className="text-[16px] font-bold text-encre">{c.libelle}</h3>
            <p className="mt-0.5 text-[13px] text-encre-douce">
              {c.statut === "CLOTUREE" ? "Clôturée" : `Échéance : ${date(c.echeance)}`}
            </p>
          </div>
          <BadgeSituation statut={m.statut} libelle={m.statutLibelle} />
        </div>
        {c.mensualite && c.nombreMois ? (
          <div className="space-y-1.5">
            <Progression valeur={m.verse} total={c.montant} libelle={`Mois payés sur ${c.libelle}`} />
            <p className="flex justify-between text-[13px]">
              <span>
                <strong>{Math.floor(m.verse / c.mensualite)} mois payés</strong> sur {c.nombreMois}
              </span>
              <span className="text-encre-douce">{fcfa(c.mensualite)} / mois</span>
            </p>
            {m.retard > 0 && (
              <p className="text-[13px] font-semibold text-rouge">En retard de {Math.ceil(m.retard / c.mensualite)} mois</p>
            )}
          </div>
        ) : m.verse > 0 && m.statut !== "SOLDE" ? (
          <div className="space-y-1.5">
            <Progression valeur={m.verse} total={c.montant} libelle={`Versé sur ${c.libelle}`} />
            <p className="flex justify-between text-[13px]">
              <span>
                Versé <strong>{fcfa(m.verse)}</strong>
              </span>
              <span className="text-encre-douce">sur {fcfa(c.montant)}</span>
            </p>
          </div>
        ) : (
          <p className="text-[15px] font-extrabold text-encre">{fcfa(c.montant)}</p>
        )}
        <span className="inline-flex items-center gap-1 text-sm font-semibold text-primaire">
          {m.disponible > 0 ? `Payer ${fcfa(m.disponible)}` : "Voir le détail"}
          <ChevronRight className="size-4" aria-hidden />
        </span>
      </Link>
    </li>
  );
}

function Groupe({ titre, liste }: { titre: string; liste: MaCotisation[] }) {
  if (liste.length === 0) return null;
  return (
    <section className="space-y-3">
      <h2 className="text-[13px] font-bold uppercase tracking-wide text-encre-douce">
        {titre} · {liste.length}
      </h2>
      <ul className="grid gap-3 md:grid-cols-2">
        {liste.map((m) => (
          <Carte key={m.cotisation.id} m={m} />
        ))}
      </ul>
    </section>
  );
}

export default function MesCotisations() {
  const { moi } = useSession();
  const fiche = moi.etudiant!;
  const membre = fiche.statut === "ACTIF";
  const { donnees: liste, erreur } = useDonnees<MaCotisation[]>(membre ? "/espace/cotisations" : null);

  return (
    <>
      <EnTetePage
        titre="Mes cotisations"
        sousTitre={
          fiche.matricule ? (
            <>
              Matricule <span className="font-mono font-bold text-encre">{fiche.matricule}</span>
            </>
          ) : undefined
        }
      />
      {!membre ? (
        <Message type="attente">
          Les cotisations s&apos;affichent ici dès que votre adhésion est validée et votre matricule attribué.
        </Message>
      ) : erreur ? (
        <Message type="erreur">{erreur.message}</Message>
      ) : !liste ? (
        <Squelette lignes={3} />
      ) : liste.length === 0 ? (
        <div className="carte text-center text-[15px] text-encre-douce">Aucune cotisation à payer pour le moment.</div>
      ) : (
        <div className="space-y-6">
          <Groupe
            titre="À payer"
            liste={liste.filter((m) => m.statut === "NON_PAYE" || m.statut === "PARTIEL" || m.statut === "EN_RETARD")}
          />
          <Groupe titre="À jour" liste={liste.filter((m) => m.statut === "A_JOUR")} />
          <Groupe titre="En attente de validation" liste={liste.filter((m) => m.statut === "EN_ATTENTE")} />
          <Groupe titre="Payées" liste={liste.filter((m) => m.statut === "SOLDE")} />
        </div>
      )}
    </>
  );
}
