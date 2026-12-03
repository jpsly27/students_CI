"use client";

import { ArrowLeft, ChevronLeft, ChevronRight, Lock, LockOpen, PencilLine, Search, X } from "lucide-react";
import Link from "next/link";
import { useParams } from "next/navigation";
import { useState, type FormEvent } from "react";
import { useSession } from "@/components/session";
import { BadgePaiement, BadgeSituation, EnTetePage, Message, Pastille, Progression, Squelette } from "@/components/ui";
import { api, ErreurApi } from "@/lib/api";
import { date, dateHeure, fcfa, periode, telephone } from "@/lib/format";
import { peut } from "@/lib/permissions";
import type { FicheCotisation, Page, PaiementCotisation, Situation, StatutSituation } from "@/lib/types";
import { useDonnees } from "@/lib/useDonnees";

const TAILLE = 25;

function Tuile({ libelle, valeur, detail, children }: { libelle: string; valeur: string; detail?: string; children?: React.ReactNode }) {
  return (
    <div className="carte space-y-2">
      <p className="text-sm font-semibold text-encre-douce">{libelle}</p>
      <p className="whitespace-nowrap text-xl font-extrabold tabular-nums text-encre sm:text-2xl">{valeur}</p>
      {children}
      {detail && <p className="text-[13px] text-encre-douce">{detail}</p>}
    </div>
  );
}

/** Versements d'un membre sur cette cotisation (panneau à côté de la liste). */
function Historique({ cotisationId, membre, fermer }: { cotisationId: string; membre: Situation; fermer: () => void }) {
  const { donnees: paiements } = useDonnees<PaiementCotisation[]>(
    `/admin/cotisations/${cotisationId}/membres/${membre.compteId}/paiements`,
  );
  return (
    <aside className="carte h-fit space-y-4 lg:sticky lg:top-6" aria-label={`Versements de ${membre.prenoms} ${membre.nom}`}>
      <div className="flex items-start justify-between gap-3">
        <div>
          <h2 className="text-lg font-bold text-encre">
            {membre.prenoms} {membre.nom}
          </h2>
          <p className="font-mono text-[13px] text-encre-douce">{membre.matricule}</p>
        </div>
        <button type="button" onClick={fermer} className="rounded-lg p-2 text-encre-douce hover:bg-surface-douce" aria-label="Fermer">
          <X className="size-5" aria-hidden />
        </button>
      </div>
      <dl className="grid grid-cols-2 gap-3 text-sm">
        <div>
          <dt className="text-encre-douce">Versé</dt>
          <dd className="font-bold">{fcfa(membre.verse)}</dd>
        </div>
        <div>
          <dt className="text-encre-douce">Reste à payer</dt>
          <dd className="font-bold">{fcfa(membre.reste)}</dd>
        </div>
      </dl>
      <Link href={`/admin/etudiants/${membre.compteId}`} className="lien text-sm">
        Voir la fiche de l&apos;étudiant
      </Link>
      <h3 className="border-t border-ligne pt-4 text-[15px] font-bold text-encre">Historique des versements</h3>
      {!paiements ? (
        <Squelette lignes={2} />
      ) : paiements.length === 0 ? (
        <p className="text-[15px] text-encre-douce">Aucun versement déclaré.</p>
      ) : (
        <ol className="space-y-3">
          {paiements.map((p) => (
            <li key={p.id} className="space-y-1 rounded-xl border border-ligne p-3">
              <div className="flex flex-wrap items-center justify-between gap-2">
                <span className="font-bold">{fcfa(p.montant)}</span>
                <BadgePaiement statut={p.statut} libelle={p.statutLibelle} />
              </div>
              <p className="text-[13px] text-encre-douce">
                {p.moyenLibelle} · {telephone(p.numeroPayeur)} · <span className="font-mono">{p.reference}</span>
              </p>
              <p className="text-[13px] text-encre-douce">Déclaré le {dateHeure(p.declareLe)}</p>
              {p.traiteLe && (
                <p className="text-[13px] text-encre-douce">
                  {p.statut === "VALIDE" ? "Validé" : "Rejeté"} le {dateHeure(p.traiteLe)} par {p.traiteParNom}
                </p>
              )}
              {p.numeroRecu && <p className="text-[13px] font-semibold text-primaire">Reçu n° {p.numeroRecu}</p>}
              {p.motifRejet && <p className="text-[13px] text-rouge">Motif : {p.motifRejet}</p>}
            </li>
          ))}
        </ol>
      )}
    </aside>
  );
}

export default function FicheDetailCotisation() {
  const { id } = useParams<{ id: string }>();
  const { moi } = useSession();
  const { donnees: fiche, erreur, remplacer } = useDonnees<FicheCotisation>(`/admin/cotisations/${id}`);
  const [statut, setStatut] = useState<StatutSituation | "">("");
  const [recherche, setRecherche] = useState("");
  const [saisie, setSaisie] = useState("");
  const [page, setPage] = useState(0);
  const [selection, setSelection] = useState<Situation | null>(null);
  const [erreurAction, setErreurAction] = useState<ErreurApi | null>(null);
  const requete = new URLSearchParams({ page: String(page), taille: String(TAILLE) });
  if (statut) requete.set("statut", statut);
  if (recherche) requete.set("recherche", recherche);
  const { donnees: membres } = useDonnees<Page<Situation>>(`/admin/cotisations/${id}/membres?${requete}`);

  if (erreur) return <Message type="erreur">{erreur.message}</Message>;
  if (!fiche) return <Squelette lignes={6} />;
  const { cotisation: c, totaux: t } = fiche;
  const gerer = peut(moi, "GERER_COTISATIONS");
  const pages = membres ? Math.max(1, Math.ceil(membres.total / TAILLE)) : 1;
  const mensualite = c.mensualite ?? 0;
  const filtres: { valeur: StatutSituation | ""; libelle: string; nombre: number }[] = mensualite
    ? [
        { valeur: "", libelle: "Tous", nombre: t.cibles },
        { valeur: "EN_RETARD", libelle: "En retard", nombre: t.enRetard },
        { valeur: "A_JOUR", libelle: "À jour", nombre: t.aJour },
        { valeur: "EN_ATTENTE", libelle: "En attente de validation", nombre: t.enAttente },
        { valeur: "SOLDE", libelle: "Soldé", nombre: t.soldes },
      ]
    : [
        { valeur: "", libelle: "Tous", nombre: t.cibles },
        { valeur: "SOLDE", libelle: "Soldé", nombre: t.soldes },
        { valeur: "PARTIEL", libelle: "Partiel", nombre: t.partiels },
        { valeur: "EN_ATTENTE", libelle: "En attente de validation", nombre: t.enAttente },
        { valeur: "NON_PAYE", libelle: "Non payé", nombre: t.nonPayes },
      ];
  const moisDus = mensualite && t.cibles ? Math.round(t.attenduADate / t.cibles / mensualite) : 0;

  async function basculer() {
    setErreurAction(null);
    try {
      remplacer(await api<FicheCotisation>(`/admin/cotisations/${id}/${c.statut === "OUVERTE" ? "cloture" : "reouverture"}`, "POST"));
    } catch (err) {
      setErreurAction(err as ErreurApi);
    }
  }

  function chercher(e: FormEvent) {
    e.preventDefault();
    setRecherche(saisie.trim());
    setPage(0);
  }

  return (
    <>
      <Link href="/admin/cotisations" className="lien mb-4 inline-flex items-center gap-1 text-sm">
        <ArrowLeft className="size-4" aria-hidden /> Cotisations
      </Link>
      <EnTetePage
        titre={c.libelle}
        sousTitre={
          <span className="flex flex-wrap items-center gap-2">
            <Pastille teinte={c.statut === "OUVERTE" ? "vert" : "neutre"}>{c.statutLibelle}</Pastille>
            <span>
              {mensualite
                ? `${fcfa(mensualite)} par mois, ${periode(c.premierMois, c.nombreMois)} · ${c.cible}`
                : `${fcfa(c.montant)} par membre · ${c.cible} · échéance ${date(c.echeance)}${
                    c.versementsMultiples ? " · plusieurs tranches" : ""
                  }`}
            </span>
          </span>
        }
        actions={
          gerer && (
            <>
              <Link href={`/admin/cotisations/${id}/modifier`} className="bouton-secondaire">
                <PencilLine className="size-4" aria-hidden /> Modifier
              </Link>
              <button type="button" className="bouton-secondaire" onClick={basculer}>
                {c.statut === "OUVERTE" ? <Lock className="size-4" aria-hidden /> : <LockOpen className="size-4" aria-hidden />}
                {c.statut === "OUVERTE" ? "Clôturer" : "Rouvrir"}
              </button>
            </>
          )
        }
      />
      {erreurAction && (
        <div className="mb-5">
          <Message type="erreur">{erreurAction.message}</Message>
        </div>
      )}

      <div className="grid grid-cols-2 gap-4 md:grid-cols-3 xl:grid-cols-5">
        {mensualite ? (
          <>
            <Tuile
              libelle="Attendu à ce jour"
              valeur={fcfa(t.attenduADate)}
              detail={`${moisDus} mois × ${t.cibles} membres · ${fcfa(t.attendu)} sur l'année`}
            />
            <Tuile
              libelle="Encaissé"
              valeur={fcfa(t.encaisse)}
              detail={`${t.attenduADate > 0 ? Math.round((t.encaisse * 100) / t.attenduADate) : 0} % de l'attendu à ce jour`}
            >
              <Progression valeur={t.encaisse} total={t.attenduADate} libelle="Encaissé sur l'attendu à ce jour" />
            </Tuile>
            <Tuile libelle="Retard cumulé" valeur={fcfa(t.retardADate)} detail={`${t.enRetard} membres en retard`} />
            <Tuile
              libelle="Membres à jour"
              valeur={`${t.aJour + t.soldes} / ${t.cibles}`}
              detail={`${t.soldes} ont déjà payé toute l'année`}
            />
          </>
        ) : (
          <>
            <Tuile libelle="Attendu" valeur={fcfa(t.attendu)} detail={`${t.cibles} membres × ${fcfa(c.montant)}`} />
            <Tuile
              libelle="Encaissé"
              valeur={fcfa(t.encaisse)}
              detail={`${t.attendu > 0 ? Math.round((t.encaisse * 100) / t.attendu) : 0} % de l'attendu`}
            >
              <Progression valeur={t.encaisse} total={t.attendu} libelle="Encaissé sur l'attendu" />
            </Tuile>
            <Tuile libelle="Reste à percevoir" valeur={fcfa(t.resteAPercevoir)} />
            <Tuile libelle="Membres soldés" valeur={`${t.soldes} / ${t.cibles}`} detail={`${t.tauxPaiement} % des membres`} />
          </>
        )}
        <Link href={`/admin/paiements?cotisationId=${id}`} className="carte space-y-2 transition-colors hover:border-primaire">
          <p className="text-sm font-semibold text-encre-douce">À valider</p>
          <p className="whitespace-nowrap text-xl font-extrabold tabular-nums text-encre sm:text-2xl">{t.paiementsEnAttente}</p>
          <p className="text-[13px] text-encre-douce">{fcfa(t.montantEnAttente)} déclarés · Traiter →</p>
        </Link>
      </div>

      <div className="mt-6 flex flex-wrap items-center gap-2" role="group" aria-label="Filtrer par situation">
        {filtres.map((f) => (
          <button
            key={f.libelle}
            type="button"
            aria-pressed={statut === f.valeur}
            onClick={() => {
              setStatut(f.valeur);
              setPage(0);
            }}
            className={`min-h-10 rounded-full border px-3.5 text-sm font-semibold ${
              statut === f.valeur ? "border-primaire bg-primaire text-white" : "border-ligne-forte bg-surface text-encre"
            }`}
          >
            {f.libelle} <span className="tabular-nums opacity-80">{f.nombre}</span>
          </button>
        ))}
        <form onSubmit={chercher} className="ml-auto flex min-w-64 gap-2" role="search">
          <label className="relative flex-1">
            <span className="sr-only">Rechercher un membre</span>
            <Search className="pointer-events-none absolute left-3 top-1/2 size-4 -translate-y-1/2 text-encre-douce" aria-hidden />
            <input
              className="champ pl-9"
              type="search"
              value={saisie}
              onChange={(e) => setSaisie(e.target.value)}
              placeholder="Nom ou matricule"
            />
          </label>
        </form>
      </div>

      <div className={`mt-4 grid gap-5 ${selection ? "lg:grid-cols-[1fr_340px]" : ""}`}>
        <div className="min-w-0">
          {!membres ? (
            <Squelette lignes={6} />
          ) : membres.elements.length === 0 ? (
            <div className="carte text-center text-[15px] text-encre-douce">Aucun membre dans cette situation.</div>
          ) : (
            <div className="overflow-x-auto rounded-2xl border border-ligne bg-surface">
              <table className="w-full min-w-[720px] text-left text-sm">
                <thead className="border-b border-ligne bg-surface-douce text-[13px] text-encre-douce">
                  <tr>
                    <th scope="col" className="px-4 py-3 font-semibold">Matricule</th>
                    <th scope="col" className="px-4 py-3 font-semibold">Étudiant</th>
                    <th scope="col" className="px-4 py-3 text-right font-semibold">
                      {mensualite ? "Mois payés" : "Versé"}
                    </th>
                    <th scope="col" className="px-4 py-3 text-right font-semibold">
                      {mensualite ? "Retard" : "Reste à payer"}
                    </th>
                    <th scope="col" className="px-4 py-3 font-semibold">Statut</th>
                    <th scope="col" className="px-4 py-3 font-semibold">Dernier versement</th>
                  </tr>
                </thead>
                <tbody className="divide-y divide-ligne">
                  {membres.elements.map((s) => (
                    <tr
                      key={s.compteId}
                      className={`cursor-pointer hover:bg-surface-douce ${selection?.compteId === s.compteId ? "bg-primaire-doux" : ""}`}
                      onClick={() => setSelection(s)}
                    >
                      <td className="px-4 py-3 font-mono text-[13px]">{s.matricule}</td>
                      <td className="px-4 py-3">
                        <button type="button" className="text-left font-semibold text-encre" onClick={() => setSelection(s)}>
                          {s.prenoms} {s.nom}
                        </button>
                        <span className="block text-[13px] text-encre-douce">{s.etablissement}</span>
                      </td>
                      <td className="px-4 py-3 text-right tabular-nums">
                        {mensualite ? `${Math.floor(s.verse / mensualite)} / ${c.nombreMois}` : fcfa(s.verse)}
                      </td>
                      <td
                        className={`px-4 py-3 text-right font-semibold tabular-nums ${mensualite && s.retard > 0 ? "text-rouge" : ""}`}
                      >
                        {mensualite
                          ? s.retard > 0
                            ? `${Math.ceil(s.retard / mensualite)} mois`
                            : "—"
                          : fcfa(s.reste)}
                      </td>
                      <td className="px-4 py-3">
                        <BadgeSituation statut={s.statut} libelle={s.statutLibelle} />
                      </td>
                      <td className="px-4 py-3 text-[13px] text-encre-douce">{date(s.dernierVersement)}</td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
          {membres && pages > 1 && (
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
        </div>
        {selection && <Historique key={selection.compteId} cotisationId={id} membre={selection} fermer={() => setSelection(null)} />}
      </div>

      <section className="carte mt-6">
        <h2 className="text-lg font-bold text-encre">Moyens de paiement proposés</h2>
        <ul className="mt-3 grid gap-3 md:grid-cols-2">
          {c.moyens.map((m, i) => (
            <li key={i} className="rounded-xl border border-ligne p-3 text-sm">
              <p className="font-bold text-encre">{m.typeLibelle}</p>
              {m.lien && <p className="break-all text-encre-douce">{m.lien}</p>}
              {m.numero && <p className="font-mono text-encre">{m.numero}</p>}
              {m.instructions && <p className="text-encre-douce">{m.instructions}</p>}
            </li>
          ))}
        </ul>
      </section>
    </>
  );
}
