"use client";

import { ChevronLeft, ChevronRight } from "lucide-react";
import { useState } from "react";
import { EnTetePage, Message, Squelette } from "@/components/ui";
import { dateHeure } from "@/lib/format";
import type { EntreeJournal, Page, ReferentielsAdmin } from "@/lib/types";
import { useDonnees } from "@/lib/useDonnees";

const TAILLE = 30;

function Changement({ avant, apres }: { avant: Record<string, unknown> | null; apres: Record<string, unknown> | null }) {
  const cles = [...new Set([...Object.keys(avant ?? {}), ...Object.keys(apres ?? {})])];
  if (cles.length === 0) return null;
  return (
    <p className="mt-1 break-words font-mono text-[12px] text-encre-douce">
      {cles
        .map((c) => {
          const a = avant?.[c];
          const b = apres?.[c];
          return a !== undefined && b !== undefined ? `${c} : ${String(a)} → ${String(b)}` : `${c} : ${String(b ?? a)}`;
        })
        .join(" · ")}
    </p>
  );
}

export default function Journal() {
  const [action, setAction] = useState("");
  const [recherche, setRecherche] = useState("");
  const [du, setDu] = useState("");
  const [au, setAu] = useState("");
  const [page, setPage] = useState(0);
  const requete = new URLSearchParams({ page: String(page), taille: String(TAILLE) });
  if (action) requete.set("action", action);
  if (recherche.trim()) requete.set("recherche", recherche.trim());
  if (du) requete.set("du", du);
  if (au) requete.set("au", au);
  const { donnees: journal, erreur } = useDonnees<Page<EntreeJournal>>(`/admin/journal?${requete}`);
  const { donnees: ref } = useDonnees<ReferentielsAdmin>("/admin/referentiels");
  const pages = journal ? Math.max(1, Math.ceil(journal.total / TAILLE)) : 1;

  function filtre<T>(changer: (v: T) => void) {
    return (v: T) => {
      changer(v);
      setPage(0);
    };
  }

  return (
    <>
      <EnTetePage titre="Journal" sousTitre="Toutes les actions sensibles, en ajout seul : personne ne peut les effacer." />
      <div className="mb-5 flex flex-wrap items-end gap-3">
        <select className="champ w-auto" value={action} onChange={(e) => filtre(setAction)(e.target.value)} aria-label="Action">
          <option value="">Toutes les actions</option>
          {ref?.actions.map((a) => (
            <option key={a.code} value={a.code}>
              {a.libelle}
            </option>
          ))}
        </select>
        <input
          className="champ w-auto min-w-56 flex-1"
          type="search"
          placeholder="Auteur ou cible"
          value={recherche}
          onChange={(e) => filtre(setRecherche)(e.target.value)}
          aria-label="Auteur ou cible"
        />
        <label className="flex items-center gap-2 text-sm font-semibold">
          Du
          <input className="champ w-auto" type="date" value={du} onChange={(e) => filtre(setDu)(e.target.value)} />
        </label>
        <label className="flex items-center gap-2 text-sm font-semibold">
          au
          <input className="champ w-auto" type="date" value={au} onChange={(e) => filtre(setAu)(e.target.value)} />
        </label>
      </div>

      {erreur && <Message type="erreur">{erreur.message}</Message>}
      {!journal ? (
        !erreur && <Squelette lignes={8} />
      ) : journal.elements.length === 0 ? (
        <div className="carte text-center text-[15px] text-encre-douce">Aucune entrée pour ces critères.</div>
      ) : (
        <ol className="divide-y divide-ligne overflow-hidden rounded-2xl border border-ligne bg-surface">
          {journal.elements.map((e) => (
            <li key={e.id} className="grid gap-1 px-4 py-3 sm:grid-cols-[11rem_1fr] sm:gap-4 sm:px-5">
              <time dateTime={e.date} className="text-[13px] tabular-nums text-encre-douce">
                {dateHeure(e.date)}
              </time>
              <div className="min-w-0">
                <p className="text-[15px]">
                  <span className="font-semibold text-encre">{e.actionLibelle}</span>
                  {e.libelleCible && <span className="text-encre"> · {e.libelleCible}</span>}
                </p>
                <p className="text-[13px] text-encre-douce">
                  par {e.acteur}
                  {e.ip && ` · ${e.ip}`}
                </p>
                <Changement avant={e.avant} apres={e.apres} />
              </div>
            </li>
          ))}
        </ol>
      )}

      {journal && pages > 1 && (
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
