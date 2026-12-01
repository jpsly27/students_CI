"use client";

import { ArrowRight } from "lucide-react";
import Link from "next/link";
import { useSession } from "@/components/session";
import { EnTetePage, Message, Squelette } from "@/components/ui";
import { date, pluriel } from "@/lib/format";
import { peut } from "@/lib/permissions";
import type { Page, PaiementCotisation, Repartition, ResumeEtudiant, Synthese } from "@/lib/types";
import { useDonnees } from "@/lib/useDonnees";

function Tuile({ libelle, valeur, detail, lien }: { libelle: string; valeur: number; detail?: string; lien?: string }) {
  const contenu = (
    <>
      <p className="text-sm font-semibold text-encre-douce">{libelle}</p>
      <p className="mt-2 text-3xl font-extrabold tabular-nums text-encre">{valeur.toLocaleString("fr-FR")}</p>
      {detail && <p className="mt-1 text-[13px] text-encre-douce">{detail}</p>}
    </>
  );
  return lien ? (
    <Link href={lien} className="carte block transition-colors hover:border-primaire">
      {contenu}
    </Link>
  ) : (
    <div className="carte">{contenu}</div>
  );
}

/** Une série, une couleur : barres horizontales classées, le nombre écrit à côté (pas de légende). */
function Repartitions({ titre, lignes }: { titre: string; lignes: Repartition[] }) {
  const max = Math.max(1, ...lignes.map((l) => l.nombre));
  return (
    <section className="carte">
      <h2 className="text-lg font-bold text-encre">{titre}</h2>
      {lignes.length === 0 ? (
        <p className="mt-3 text-[15px] text-encre-douce">Aucun membre pour l&apos;instant.</p>
      ) : (
        <ul className="mt-4 space-y-3">
          {lignes.map((l) => (
            <li key={l.libelle} title={`${l.libelle} : ${pluriel(l.nombre, "membre")}`}>
              <div className="flex items-baseline justify-between gap-3 text-sm">
                <span className="truncate font-semibold text-encre">{l.libelle}</span>
                <span className="tabular-nums text-encre-douce">{l.nombre.toLocaleString("fr-FR")}</span>
              </div>
              <div className="mt-1.5 h-2 rounded-r bg-surface-douce" aria-hidden>
                <div className="h-2 rounded-r bg-primaire" style={{ width: `${(l.nombre / max) * 100}%` }} />
              </div>
            </li>
          ))}
        </ul>
      )}
    </section>
  );
}

export default function AccueilBureau() {
  const { moi } = useSession();
  const { donnees: synthese, erreur } = useDonnees<Synthese>("/admin/synthese");
  const { donnees: aValider } = useDonnees<Page<ResumeEtudiant>>("/admin/etudiants?aValider=true&taille=5");
  const voitCotisations = peut(moi, "CONSULTER_COTISATIONS");
  const { donnees: paiements } = useDonnees<Page<PaiementCotisation>>(
    voitCotisations ? "/admin/paiements?statut=DECLARE&taille=1" : null,
  );

  return (
    <>
      <EnTetePage titre="Tableau de bord" sousTitre={`Bonjour ${moi.compte.nom.split(" ")[0]} · ${moi.bureau!.libelle}`} />
      {erreur && <Message type="erreur">{erreur.message}</Message>}
      {!synthese ? (
        !erreur && <Squelette lignes={4} />
      ) : (
        <div className="space-y-5">
          <div className={`grid grid-cols-2 gap-4 ${voitCotisations ? "lg:grid-cols-5" : "lg:grid-cols-4"}`}>
            <Tuile libelle="Membres" valeur={synthese.membres} detail={`+${synthese.nouveauxDuMois} ce mois-ci`} lien="/admin/etudiants?statut=ACTIF" />
            {voitCotisations && (
              <Tuile libelle="Paiements à valider" valeur={paiements?.total ?? 0} detail="Déclarés par les membres" lien="/admin/paiements" />
            )}
            <Tuile libelle="Adhésions à valider" valeur={synthese.aValider} detail="Adresse e-mail confirmée" lien="/admin/etudiants?aValider=true" />
            <Tuile libelle="Adresses à confirmer" valeur={synthese.aConfirmer} detail="Inscrits sans confirmation" />
            <Tuile libelle="Adhésions refusées" valeur={synthese.refuses} lien="/admin/etudiants?statut=REFUSE" />
          </div>

          <section className="carte">
            <div className="flex items-center justify-between gap-3">
              <h2 className="text-lg font-bold text-encre">À valider</h2>
              <Link href="/admin/etudiants?aValider=true" className="lien inline-flex items-center gap-1 text-sm">
                Tout voir <ArrowRight className="size-4" aria-hidden />
              </Link>
            </div>
            {!aValider ? (
              <div className="mt-4">
                <Squelette lignes={2} />
              </div>
            ) : aValider.elements.length === 0 ? (
              <p className="mt-3 text-[15px] text-encre-douce">Aucune adhésion en attente. Tout est à jour.</p>
            ) : (
              <ul className="mt-3 divide-y divide-ligne">
                {aValider.elements.map((e) => (
                  <li key={e.compteId}>
                    <Link href={`/admin/etudiants/${e.compteId}`} className="flex flex-wrap items-center justify-between gap-2 py-3 hover:text-primaire">
                      <span className="font-semibold">
                        {e.prenoms} {e.nom}
                      </span>
                      <span className="text-sm text-encre-douce">
                        {e.etablissement} · inscrit le {date(e.creeLe)}
                      </span>
                    </Link>
                  </li>
                ))}
              </ul>
            )}
          </section>

          <div className="grid gap-5 lg:grid-cols-2">
            <Repartitions titre="Membres par établissement" lignes={synthese.parEtablissement} />
            <Repartitions titre="Membres par ville" lignes={synthese.parVille} />
          </div>
        </div>
      )}
    </>
  );
}
