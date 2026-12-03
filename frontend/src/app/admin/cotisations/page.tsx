"use client";

import { Plus } from "lucide-react";
import Link from "next/link";
import { useState } from "react";
import { useSession } from "@/components/session";
import { EnTetePage, Message, Pastille, Progression, Squelette } from "@/components/ui";
import { date, fcfa, periode, pluriel } from "@/lib/format";
import { peut } from "@/lib/permissions";
import type { FicheCotisation, StatutCotisation } from "@/lib/types";
import { useDonnees } from "@/lib/useDonnees";

const ONGLETS: { valeur: StatutCotisation | ""; libelle: string }[] = [
  { valeur: "OUVERTE", libelle: "Ouvertes" },
  { valeur: "CLOTUREE", libelle: "Clôturées" },
  { valeur: "", libelle: "Toutes" },
];

export default function Cotisations() {
  const { moi } = useSession();
  const [statut, setStatut] = useState<StatutCotisation | "">("OUVERTE");
  const { donnees: liste, erreur } = useDonnees<FicheCotisation[]>(`/admin/cotisations${statut ? `?statut=${statut}` : ""}`);

  return (
    <>
      <EnTetePage
        titre="Cotisations"
        sousTitre="Encaissé = paiements validés par le trésorier sur le relevé du compte de l'association."
        actions={
          peut(moi, "GERER_COTISATIONS") && (
            <Link href="/admin/cotisations/nouvelle" className="bouton-primaire">
              <Plus className="size-5" aria-hidden /> Nouvelle cotisation
            </Link>
          )
        }
      />
      <div className="mb-5 inline-flex rounded-xl border border-ligne bg-surface p-1" role="tablist" aria-label="Statut">
        {ONGLETS.map((o) => (
          <button
            key={o.libelle}
            type="button"
            role="tab"
            aria-selected={statut === o.valeur}
            onClick={() => setStatut(o.valeur)}
            className={`min-h-10 rounded-lg px-4 text-sm font-semibold ${
              statut === o.valeur ? "bg-primaire text-white" : "text-encre-douce hover:text-encre"
            }`}
          >
            {o.libelle}
          </button>
        ))}
      </div>

      {erreur && <Message type="erreur">{erreur.message}</Message>}
      {!liste ? (
        !erreur && <Squelette lignes={3} />
      ) : liste.length === 0 ? (
        <div className="carte text-center text-[15px] text-encre-douce">Aucune cotisation ici pour le moment.</div>
      ) : (
        <ul className="space-y-3">
          {liste.map(({ cotisation: c, totaux: t }) => (
            <li key={c.id}>
              <Link
                href={`/admin/cotisations/${c.id}`}
                className="carte grid gap-4 transition-colors hover:border-primaire md:grid-cols-[1.4fr_1.6fr_auto] md:items-center"
              >
                <div className="min-w-0">
                  <h2 className="text-[17px] font-bold text-encre">{c.libelle}</h2>
                  <p className="mt-0.5 text-[13px] text-encre-douce">
                    {c.mensualite
                      ? `${fcfa(c.mensualite)} par mois, ${periode(c.premierMois, c.nombreMois)} · ${c.cible}`
                      : `${fcfa(c.montant)} par membre · ${c.cible} · échéance ${date(c.echeance)}`}
                  </p>
                  <div className="mt-2 flex flex-wrap gap-1.5">
                    {c.statut === "CLOTUREE" && <Pastille>Clôturée</Pastille>}
                    {c.mensualite ? (
                      <Pastille teinte="vert">Mensuelle</Pastille>
                    ) : (
                      c.versementsMultiples && <Pastille>Plusieurs tranches</Pastille>
                    )}
                    {c.mensualite && t.enRetard > 0 && <Pastille teinte="rouge">{t.enRetard} en retard</Pastille>}
                    {t.paiementsEnAttente > 0 && (
                      <Pastille teinte="orange">{pluriel(t.paiementsEnAttente, "paiement à valider", "paiements à valider")}</Pastille>
                    )}
                  </div>
                </div>
                <div className="space-y-1.5">
                  <p className="flex flex-wrap justify-between gap-2 text-sm">
                    <span>
                      Encaissé <strong>{fcfa(t.encaisse)}</strong>
                    </span>
                    <span className="text-encre-douce">
                      sur {fcfa(c.mensualite ? t.attenduADate : t.attendu)}
                      {c.mensualite ? " attendus à ce jour" : ""}
                    </span>
                  </p>
                  <Progression
                    valeur={t.encaisse}
                    total={c.mensualite ? t.attenduADate : t.attendu}
                    libelle={`Encaissé sur ${c.libelle}`}
                  />
                  <p className="text-[13px] text-encre-douce">
                    {c.mensualite
                      ? `${t.aJour + t.soldes} membres à jour sur ${t.cibles}`
                      : `${t.soldes} membres soldés sur ${t.cibles} (${t.tauxPaiement} %)`}
                  </p>
                </div>
                <span className="text-sm font-semibold text-primaire">Voir le détail →</span>
              </Link>
            </li>
          ))}
        </ul>
      )}
    </>
  );
}
