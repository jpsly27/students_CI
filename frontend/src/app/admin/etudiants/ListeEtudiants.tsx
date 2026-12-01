"use client";

import { ChevronLeft, ChevronRight, Search } from "lucide-react";
import Link from "next/link";
import { useRouter, useSearchParams } from "next/navigation";
import { useState, type FormEvent } from "react";
import { BadgeStatut, EnTetePage, Message, Pastille, Squelette } from "@/components/ui";
import { date, pluriel, telephone } from "@/lib/format";
import type { Page, ReferentielsAdmin, ReferentielsPublics, ResumeEtudiant } from "@/lib/types";
import { useDonnees } from "@/lib/useDonnees";

const TAILLE = 20;

export function ListeEtudiants() {
  const router = useRouter();
  const params = useSearchParams();
  const recherche = params.get("recherche") ?? "";
  const statut = params.get("statut") ?? "";
  const etablissementId = params.get("etablissementId") ?? "";
  const aValider = params.get("aValider") === "true";
  const page = Number(params.get("page") ?? "0") || 0;
  const [saisie, setSaisie] = useState(recherche);

  const requete = new URLSearchParams({ page: String(page), taille: String(TAILLE) });
  if (recherche) requete.set("recherche", recherche);
  if (statut) requete.set("statut", statut);
  if (etablissementId) requete.set("etablissementId", etablissementId);
  if (aValider) requete.set("aValider", "true");
  const { donnees: liste, erreur } = useDonnees<Page<ResumeEtudiant>>(`/admin/etudiants?${requete}`);
  const { donnees: refAdmin } = useDonnees<ReferentielsAdmin>("/admin/referentiels");
  const { donnees: refPublic } = useDonnees<ReferentielsPublics>("/public/referentiels");

  function filtrer(changements: Record<string, string>) {
    const suivant = new URLSearchParams(params.toString());
    Object.entries(changements).forEach(([cle, valeur]) => (valeur ? suivant.set(cle, valeur) : suivant.delete(cle)));
    if (!("page" in changements)) suivant.delete("page");
    router.replace(`/admin/etudiants${suivant.size ? `?${suivant}` : ""}`);
  }

  function chercher(e: FormEvent) {
    e.preventDefault();
    filtrer({ recherche: saisie.trim() });
  }

  const pages = liste ? Math.max(1, Math.ceil(liste.total / TAILLE)) : 1;

  return (
    <>
      <EnTetePage titre="Étudiants" sousTitre={liste ? pluriel(liste.total, "étudiant trouvé", "étudiants trouvés") : " "} />

      <div className="mb-5 flex flex-wrap items-end gap-3">
        <form onSubmit={chercher} className="flex min-w-64 flex-1 gap-2" role="search">
          <label className="relative flex-1">
            <span className="sr-only">Rechercher</span>
            <Search className="pointer-events-none absolute left-3 top-1/2 size-4 -translate-y-1/2 text-encre-douce" aria-hidden />
            <input
              className="champ pl-9"
              type="search"
              value={saisie}
              onChange={(e) => setSaisie(e.target.value)}
              placeholder="Nom, matricule, e-mail ou téléphone"
            />
          </label>
          <button type="submit" className="bouton-secondaire">
            Chercher
          </button>
        </form>
        <select
          className="champ w-auto"
          value={statut}
          onChange={(e) => filtrer({ statut: e.target.value, aValider: "" })}
          aria-label="Statut de l'adhésion"
        >
          <option value="">Tous les statuts</option>
          {refAdmin?.statuts.map((s) => (
            <option key={s.code} value={s.code}>
              {s.libelle}
            </option>
          ))}
        </select>
        <select
          className="champ w-auto max-w-64"
          value={etablissementId}
          onChange={(e) => filtrer({ etablissementId: e.target.value })}
          aria-label="Établissement"
        >
          <option value="">Tous les établissements</option>
          {refPublic?.etablissements.map((e) => (
            <option key={e.id} value={e.id}>
              {e.sigle ?? e.nom}
            </option>
          ))}
        </select>
        <label className="flex min-h-11 items-center gap-2 text-sm font-semibold">
          <input
            type="checkbox"
            className="size-4 accent-[var(--primaire)]"
            checked={aValider}
            onChange={(e) => filtrer({ aValider: e.target.checked ? "true" : "", statut: "" })}
          />
          À valider seulement
        </label>
      </div>

      {erreur && <Message type="erreur">{erreur.message}</Message>}
      {!liste ? (
        !erreur && <Squelette lignes={6} />
      ) : liste.elements.length === 0 ? (
        <div className="carte text-center text-[15px] text-encre-douce">Aucun étudiant ne correspond à ces critères.</div>
      ) : (
        <div className="overflow-hidden rounded-2xl border border-ligne bg-surface">
          <table className="w-full text-left text-sm">
            <thead className="hidden border-b border-ligne bg-surface-douce text-[13px] text-encre-douce md:table-header-group">
              <tr>
                <th scope="col" className="px-4 py-3 font-semibold">Étudiant</th>
                <th scope="col" className="px-4 py-3 font-semibold">Matricule</th>
                <th scope="col" className="px-4 py-3 font-semibold">Établissement</th>
                <th scope="col" className="px-4 py-3 font-semibold">Statut</th>
                <th scope="col" className="px-4 py-3 font-semibold">Inscrit le</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-ligne">
              {liste.elements.map((e) => (
                <tr
                  key={e.compteId}
                  className="relative flex flex-col gap-1 px-4 py-3 hover:bg-surface-douce md:table-row md:p-0"
                >
                  <td className="md:px-4 md:py-3">
                    <Link href={`/admin/etudiants/${e.compteId}`} className="font-semibold text-encre after:absolute after:inset-0">
                      {e.prenoms} {e.nom}
                    </Link>
                    <span className="block text-[13px] text-encre-douce">
                      {e.email} · {telephone(e.telephone)}
                    </span>
                  </td>
                  <td className="font-mono text-[13px] md:px-4 md:py-3">{e.matricule ?? "—"}</td>
                  <td className="md:px-4 md:py-3">
                    {e.etablissement}
                    <span className="block text-[13px] text-encre-douce">
                      {e.niveauLibelle} · {e.ville}
                    </span>
                  </td>
                  <td className="md:px-4 md:py-3">
                    <span className="flex flex-wrap gap-1.5">
                      <BadgeStatut statut={e.statut} libelle={e.statutLibelle} />
                      {!e.emailConfirme && <Pastille teinte="orange">E-mail à confirmer</Pastille>}
                      {!e.compteActif && <Pastille teinte="rouge">Désactivé</Pastille>}
                    </span>
                  </td>
                  <td className="text-[13px] text-encre-douce md:px-4 md:py-3">{date(e.creeLe)}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}

      {liste && pages > 1 && (
        <nav className="mt-4 flex items-center justify-center gap-3" aria-label="Pages">
          <button
            type="button"
            className="bouton-secondaire min-h-10 px-3"
            disabled={page === 0}
            onClick={() => filtrer({ page: String(page - 1) })}
          >
            <ChevronLeft className="size-4" aria-hidden /> Précédente
          </button>
          <span className="text-sm text-encre-douce">
            Page {page + 1} sur {pages}
          </span>
          <button
            type="button"
            className="bouton-secondaire min-h-10 px-3"
            disabled={page + 1 >= pages}
            onClick={() => filtrer({ page: String(page + 1) })}
          >
            Suivante <ChevronRight className="size-4" aria-hidden />
          </button>
        </nav>
      )}
    </>
  );
}
