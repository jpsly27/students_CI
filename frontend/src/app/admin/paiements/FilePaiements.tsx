"use client";

import { BadgeCheck, ChevronLeft, ChevronRight, XCircle } from "lucide-react";
import Link from "next/link";
import { useRouter, useSearchParams } from "next/navigation";
import { useState } from "react";
import { useSession } from "@/components/session";
import { BadgePaiement, Champ, EnTetePage, Message, Squelette } from "@/components/ui";
import { api, ErreurApi } from "@/lib/api";
import { dateHeure, fcfa, pluriel, telephone } from "@/lib/format";
import { peut } from "@/lib/permissions";
import type { Page, PaiementCotisation, StatutPaiement } from "@/lib/types";
import { useDonnees } from "@/lib/useDonnees";

const TAILLE = 25;
const ONGLETS: { valeur: StatutPaiement; libelle: string }[] = [
  { valeur: "DECLARE", libelle: "À valider" },
  { valeur: "VALIDE", libelle: "Validés" },
  { valeur: "REJETE", libelle: "Rejetés" },
];

function Ligne({ p, traiter, recharger }: { p: PaiementCotisation; traiter: boolean; recharger: () => void }) {
  const [rejet, setRejet] = useState(false);
  const [motif, setMotif] = useState("");
  const [erreur, setErreur] = useState<ErreurApi | null>(null);
  const [envoi, setEnvoi] = useState(false);

  async function agir(chemin: string, corps?: object) {
    setEnvoi(true);
    setErreur(null);
    try {
      await api(`/admin/paiements/${p.id}/${chemin}`, "POST", corps ?? {});
      recharger();
    } catch (err) {
      setErreur(err as ErreurApi);
    } finally {
      setEnvoi(false);
    }
  }

  return (
    <li className="carte space-y-3">
      <div className="grid gap-4 md:grid-cols-[1.3fr_1fr_1.2fr_auto] md:items-start">
        <div className="min-w-0">
          <Link href={`/admin/etudiants/${p.etudiantId}`} className="font-bold text-encre hover:text-primaire">
            {p.etudiantNom}
          </Link>
          <p className="font-mono text-[13px] text-encre-douce">{p.matricule}</p>
          <Link href={`/admin/cotisations/${p.cotisationId}`} className="mt-1 block text-[13px] text-encre-douce hover:text-primaire">
            {p.cotisationLibelle}
          </Link>
        </div>
        <div>
          <p className="text-xl font-extrabold tabular-nums text-encre">{fcfa(p.montant)}</p>
          <p className="text-[13px] text-encre-douce">sur {fcfa(p.cotisationMontant)}</p>
        </div>
        <dl className="grid gap-1 text-sm">
          <div className="flex gap-2">
            <dt className="text-encre-douce">Moyen</dt>
            <dd className="font-semibold">{p.moyenLibelle}</dd>
          </div>
          <div className="flex gap-2">
            <dt className="text-encre-douce">Numéro</dt>
            <dd className="font-semibold">{telephone(p.numeroPayeur)}</dd>
          </div>
          <div className="flex gap-2">
            <dt className="text-encre-douce">Transaction</dt>
            <dd className="select-all break-all font-mono font-semibold">{p.reference}</dd>
          </div>
          <div className="flex gap-2">
            <dt className="text-encre-douce">Déclaré le</dt>
            <dd>{dateHeure(p.declareLe)}</dd>
          </div>
        </dl>
        <div className="flex flex-col items-start gap-2 md:items-end">
          <BadgePaiement statut={p.statut} libelle={p.statutLibelle} />
          {p.numeroRecu && <span className="text-[13px] font-semibold text-primaire">Reçu {p.numeroRecu}</span>}
          {p.traiteParNom && (
            <span className="text-[13px] text-encre-douce">
              par {p.traiteParNom}, le {dateHeure(p.traiteLe)}
            </span>
          )}
        </div>
      </div>
      {p.motifRejet && <p className="text-sm text-rouge">Motif : {p.motifRejet}</p>}
      {erreur && <Message type="erreur">{erreur.message}</Message>}
      {traiter && p.statut === "DECLARE" && (
        <div className="space-y-3 border-t border-ligne pt-3">
          <div className="flex flex-wrap gap-2">
            <button type="button" className="bouton-primaire" disabled={envoi} onClick={() => agir("validation")}>
              <BadgeCheck className="size-5" aria-hidden /> Valider : trouvé sur le relevé
            </button>
            <button type="button" className="bouton-danger" onClick={() => setRejet(!rejet)}>
              <XCircle className="size-5" aria-hidden /> Rejeter
            </button>
          </div>
          {rejet && (
            <form
              className="flex flex-wrap items-end gap-2"
              onSubmit={(e) => {
                e.preventDefault();
                agir("rejet", { motif });
              }}
            >
              <Champ libelle="Motif (envoyé à l'étudiant)" erreur={erreur?.champ("motif")} className="min-w-72 flex-1">
                <input
                  className="champ"
                  value={motif}
                  onChange={(e) => setMotif(e.target.value)}
                  placeholder="Ex. : transaction introuvable dans le relevé du 1er décembre"
                />
              </Champ>
              <button type="submit" className="bouton-danger" disabled={envoi || !motif.trim()}>
                Confirmer le rejet
              </button>
            </form>
          )}
        </div>
      )}
    </li>
  );
}

export function FilePaiements() {
  const { moi } = useSession();
  const router = useRouter();
  const params = useSearchParams();
  const cotisationId = params.get("cotisationId") ?? "";
  const [statut, setStatut] = useState<StatutPaiement>("DECLARE");
  const [page, setPage] = useState(0);
  const requete = new URLSearchParams({ statut, page: String(page), taille: String(TAILLE) });
  if (cotisationId) requete.set("cotisationId", cotisationId);
  const { donnees: liste, erreur, recharger } = useDonnees<Page<PaiementCotisation>>(`/admin/paiements?${requete}`);
  const pages = liste ? Math.max(1, Math.ceil(liste.total / TAILLE)) : 1;
  const traiter = peut(moi, "VALIDER_PAIEMENTS");

  return (
    <>
      <EnTetePage
        titre="Paiements"
        sousTitre="Comparez chaque déclaration (numéro, transaction, montant) avec le relevé du compte marchand avant de valider."
      />
      <div className="mb-5 flex flex-wrap items-center gap-3">
        <div className="inline-flex rounded-xl border border-ligne bg-surface p-1" role="tablist" aria-label="Statut">
          {ONGLETS.map((o) => (
            <button
              key={o.valeur}
              type="button"
              role="tab"
              aria-selected={statut === o.valeur}
              onClick={() => {
                setStatut(o.valeur);
                setPage(0);
              }}
              className={`min-h-10 rounded-lg px-4 text-sm font-semibold ${
                statut === o.valeur ? "bg-primaire text-white" : "text-encre-douce hover:text-encre"
              }`}
            >
              {o.libelle}
            </button>
          ))}
        </div>
        {cotisationId && (
          <button type="button" className="lien text-sm" onClick={() => router.replace("/admin/paiements")}>
            Afficher toutes les cotisations
          </button>
        )}
        {liste && <span className="text-sm text-encre-douce">{pluriel(liste.total, "paiement")}</span>}
      </div>
      {!traiter && statut === "DECLARE" && (
        <div className="mb-4">
          <Message type="info">Seuls le président et le trésorier valident les paiements.</Message>
        </div>
      )}

      {erreur && <Message type="erreur">{erreur.message}</Message>}
      {!liste ? (
        !erreur && <Squelette lignes={4} />
      ) : liste.elements.length === 0 ? (
        <div className="carte text-center text-[15px] text-encre-douce">
          {statut === "DECLARE" ? "Aucun paiement à valider. Tout est à jour." : "Aucun paiement ici."}
        </div>
      ) : (
        <ul className="space-y-3">
          {liste.elements.map((p) => (
            <Ligne key={p.id} p={p} traiter={traiter} recharger={recharger} />
          ))}
        </ul>
      )}

      {liste && pages > 1 && (
        <nav className="mt-4 flex items-center justify-center gap-3" aria-label="Pages">
          <button type="button" className="bouton-secondaire min-h-10 px-3" disabled={page === 0} onClick={() => setPage(page - 1)}>
            <ChevronLeft className="size-4" aria-hidden /> Précédente
          </button>
          <span className="text-sm text-encre-douce">
            Page {page + 1} sur {pages}
          </span>
          <button
            type="button"
            className="bouton-secondaire min-h-10 px-3"
            disabled={page + 1 >= pages}
            onClick={() => setPage(page + 1)}
          >
            Suivante <ChevronRight className="size-4" aria-hidden />
          </button>
        </nav>
      )}
    </>
  );
}
