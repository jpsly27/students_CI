"use client";

import { ArrowLeft, Check, Copy, ExternalLink } from "lucide-react";
import Link from "next/link";
import { useParams } from "next/navigation";
import { useState, type FormEvent } from "react";
import { useSession } from "@/components/session";
import { BadgePaiement, BadgeSituation, Champ, EnTetePage, Info, Message, Progression, Squelette } from "@/components/ui";
import { api, ErreurApi } from "@/lib/api";
import { date, dateHeure, fcfa, periode, telephone } from "@/lib/format";
import type { MaCotisation, Moyen } from "@/lib/types";
import { useDonnees } from "@/lib/useDonnees";

function Copier({ valeur }: { valeur: string }) {
  const [fait, setFait] = useState(false);
  return (
    <button
      type="button"
      className="inline-flex min-h-9 items-center gap-1 rounded-lg border border-ligne-forte px-2.5 text-sm font-semibold"
      onClick={async () => {
        try {
          await navigator.clipboard.writeText(valeur);
          setFait(true);
          setTimeout(() => setFait(false), 2000);
        } catch {
          // presse-papiers refusé : la valeur reste sélectionnable
        }
      }}
    >
      {fait ? <Check className="size-4" aria-hidden /> : <Copy className="size-4" aria-hidden />}
      {fait ? "Copié" : "Copier"}
    </button>
  );
}

/** Étape 1 : le moyen choisi, et comment payer avec (lien ouvert dans l'application, ou code et instructions). */
function CommentPayer({ moyen, montant }: { moyen: Moyen; montant: number }) {
  return (
    <div className="space-y-3 rounded-xl bg-surface-douce p-4">
      {moyen.lien && (
        <a href={moyen.lien} target="_blank" rel="noopener noreferrer" className="bouton-primaire w-full">
          Ouvrir {moyen.typeLibelle} et payer {fcfa(montant)}
          <ExternalLink className="size-4" aria-hidden />
        </a>
      )}
      {moyen.numero && (
        <div className="flex flex-wrap items-center justify-between gap-2">
          <div>
            <p className="text-[13px] font-semibold text-encre-douce">Numéro ou code marchand</p>
            <p className="select-all font-mono text-lg font-bold text-encre">{moyen.numero}</p>
          </div>
          <Copier valeur={moyen.numero} />
        </div>
      )}
      {moyen.instructions && <p className="text-sm text-encre">{moyen.instructions}</p>}
      <p className="text-[13px] text-encre-douce">
        Montant à envoyer : <strong className="text-encre">{fcfa(montant)}</strong>. Gardez le SMS de confirmation : il contient
        l&apos;identifiant de la transaction.
      </p>
    </div>
  );
}

function Payer({ m, apres }: { m: MaCotisation; apres: (maj: MaCotisation) => void }) {
  const { moi } = useSession();
  const c = m.cotisation;
  const [moyen, setMoyen] = useState(c.moyens[0]?.type ?? "");
  const [montant, setMontant] = useState(String(m.disponible));
  // Cotisation mensuelle : on paie des mois entiers, par défaut ceux en retard (au moins un).
  const moisMax = c.mensualite ? Math.floor(m.disponible / c.mensualite) : 0;
  const [nbMois, setNbMois] = useState(
    c.mensualite ? Math.min(moisMax, Math.max(1, Math.ceil(m.retard / c.mensualite))) : 0,
  );
  const [numero, setNumero] = useState(moi.etudiant?.telephone ?? "");
  const [reference, setReference] = useState("");
  const [erreur, setErreur] = useState<ErreurApi | null>(null);
  const [envoi, setEnvoi] = useState(false);
  const choisi = c.moyens.find((x) => x.type === moyen);
  const montantNombre = c.mensualite ? nbMois * c.mensualite : c.versementsMultiples ? Number(montant) || 0 : m.disponible;

  async function declarer(e: FormEvent) {
    e.preventDefault();
    setEnvoi(true);
    setErreur(null);
    try {
      apres(
        await api<MaCotisation>(`/espace/cotisations/${c.id}/paiements`, "POST", {
          montant: montantNombre,
          moyen,
          numeroPayeur: numero,
          reference,
        }),
      );
    } catch (err) {
      setErreur(err as ErreurApi);
    } finally {
      setEnvoi(false);
    }
  }

  return (
    <form onSubmit={declarer} className="carte space-y-5" noValidate>
      <div>
        <h2 className="text-lg font-bold text-encre">Payer</h2>
        <p className="mt-1 text-[15px] text-encre-douce">
          1. Payez par mobile money, 2. déclarez le paiement ici. Le trésorier le valide sur le relevé du compte de
          l&apos;association, puis vous recevez votre reçu par e-mail.
        </p>
      </div>

      {c.mensualite ? (
        <Champ
          libelle="Nombre de mois que vous payez"
          erreur={erreur?.champ("montant")}
          aide={`${fcfa(c.mensualite)} par mois, ${moisMax} mois au plus. Vous pouvez payer plusieurs mois en un seul transfert.`}
        >
          <select className="champ" value={nbMois} onChange={(e) => setNbMois(Number(e.target.value))}>
            {Array.from({ length: moisMax }, (_, i) => (
              <option key={i + 1} value={i + 1}>
                {i + 1} mois · {fcfa((i + 1) * c.mensualite!)}
              </option>
            ))}
          </select>
        </Champ>
      ) : c.versementsMultiples && (
        <Champ libelle="Montant que vous versez (FCFA)" erreur={erreur?.champ("montant")} aide={`${fcfa(m.disponible)} au plus.`}>
          <input
            className="champ"
            inputMode="numeric"
            value={montant}
            onChange={(e) => setMontant(e.target.value.replace(/\D/g, ""))}
            aria-invalid={!!erreur?.champ("montant")}
          />
        </Champ>
      )}

      <fieldset className="space-y-2">
        <legend className="mb-2 text-sm font-semibold text-encre">Moyen de paiement</legend>
        <div className="grid gap-2 sm:grid-cols-2">
          {c.moyens.map((x) => (
            <label
              key={x.type}
              className={`flex min-h-12 cursor-pointer items-center gap-3 rounded-xl border px-4 text-[15px] font-semibold ${
                moyen === x.type ? "border-primaire bg-primaire-doux text-primaire" : "border-ligne-forte bg-surface"
              }`}
            >
              <input
                type="radio"
                name="moyen"
                value={x.type}
                checked={moyen === x.type}
                onChange={() => setMoyen(x.type)}
                className="size-4 accent-[var(--primaire)]"
              />
              {x.typeLibelle}
            </label>
          ))}
        </div>
        {erreur?.champ("moyen") && <p className="text-[13px] font-semibold text-rouge">{erreur.champ("moyen")}</p>}
      </fieldset>

      {choisi && <CommentPayer moyen={choisi} montant={montantNombre} />}

      <div className="space-y-4 border-t border-ligne pt-5">
        <h3 className="text-[15px] font-bold text-encre">Après le paiement : déclarez-le</h3>
        {erreur && !erreur.champ("montant") && !erreur.champ("numeroPayeur") && !erreur.champ("reference") && !erreur.champ("moyen") && (
          <Message type="erreur">{erreur.message}</Message>
        )}
        <div className="grid gap-4 sm:grid-cols-2">
          <Champ libelle="Numéro qui a payé" erreur={erreur?.champ("numeroPayeur")}>
            <input
              className="champ"
              type="tel"
              inputMode="tel"
              value={numero}
              onChange={(e) => setNumero(e.target.value)}
              aria-invalid={!!erreur?.champ("numeroPayeur")}
            />
          </Champ>
          <Champ
            libelle="Identifiant de la transaction"
            erreur={erreur?.champ("reference")}
            aide="Dans le SMS de confirmation de l'opérateur."
          >
            <input
              className="champ font-mono uppercase"
              value={reference}
              onChange={(e) => setReference(e.target.value)}
              autoCapitalize="characters"
              aria-invalid={!!erreur?.champ("reference")}
            />
          </Champ>
        </div>
        <button type="submit" className="bouton-primaire w-full sm:w-auto" disabled={envoi || !reference.trim()}>
          {envoi ? "Envoi…" : "Déclarer mon paiement"}
        </button>
      </div>
    </form>
  );
}

export default function DetailCotisation() {
  const { id } = useParams<{ id: string }>();
  const { donnees: m, erreur, remplacer } = useDonnees<MaCotisation>(`/espace/cotisations/${id}`);
  const [declare, setDeclare] = useState(false);

  if (erreur) return <Message type="erreur">{erreur.message}</Message>;
  if (!m) return <Squelette lignes={5} />;
  const c = m.cotisation;

  return (
    <>
      <Link href="/espace/cotisations" className="lien mb-4 inline-flex items-center gap-1 text-sm">
        <ArrowLeft className="size-4" aria-hidden /> Mes cotisations
      </Link>
      <EnTetePage titre={c.libelle} sousTitre={<BadgeSituation statut={m.statut} libelle={m.statutLibelle} />} />

      <div className="grid gap-5 lg:grid-cols-[1fr_1.3fr]">
        <div className="space-y-5">
          <section className="carte space-y-4">
            {c.mensualite && c.nombreMois ? (
              <dl className="grid grid-cols-2 gap-4">
                <Info libelle="Mensualité">{fcfa(c.mensualite)}</Info>
                <Info libelle="Période">{periode(c.premierMois, c.nombreMois)}</Info>
                <Info libelle="Mois payés">
                  {Math.floor(m.verse / c.mensualite)} sur {c.nombreMois}
                </Info>
                <Info libelle="Retard">
                  {m.retard > 0 ? (
                    <span className="font-semibold text-rouge">
                      {Math.ceil(m.retard / c.mensualite)} mois · {fcfa(m.retard)}
                    </span>
                  ) : (
                    "Aucun"
                  )}
                </Info>
              </dl>
            ) : (
              <dl className="grid grid-cols-2 gap-4">
                <Info libelle="Montant">{fcfa(c.montant)}</Info>
                <Info libelle="Échéance">{c.statut === "CLOTUREE" ? "Clôturée" : date(c.echeance)}</Info>
                <Info libelle="Versé">{fcfa(m.verse)}</Info>
                <Info libelle="Reste à payer">{fcfa(m.reste)}</Info>
              </dl>
            )}
            <Progression valeur={m.verse} total={c.montant} libelle="Part versée" />
            {m.enAttente > 0 && (
              <p className="text-[13px] text-orange-encre">{fcfa(m.enAttente)} en attente de validation par le trésorier.</p>
            )}
            {c.description && <p className="whitespace-pre-line text-[15px] text-encre-douce">{c.description}</p>}
            <p className="text-[13px] text-encre-douce">
              {c.mensualite
                ? "Payez un ou plusieurs mois à la fois."
                : c.versementsMultiples
                  ? "Paiement possible en plusieurs tranches."
                  : "Se paie en une seule fois."}
            </p>
          </section>

          {m.paiements.length > 0 && (
            <section className="carte">
              <h2 className="text-lg font-bold text-encre">Mes paiements</h2>
              <ul className="mt-3 divide-y divide-ligne">
                {m.paiements.map((p) => (
                  <li key={p.id} className="space-y-1 py-3">
                    <div className="flex flex-wrap items-center justify-between gap-2">
                      <span className="font-bold text-encre">{fcfa(p.montant)}</span>
                      <BadgePaiement statut={p.statut} libelle={p.statutLibelle} />
                    </div>
                    <p className="text-[13px] text-encre-douce">
                      {p.moyenLibelle} · {telephone(p.numeroPayeur)} · <span className="font-mono">{p.reference}</span> · déclaré le{" "}
                      {dateHeure(p.declareLe)}
                    </p>
                    {p.numeroRecu && <p className="text-[13px] font-semibold text-primaire">Reçu n° {p.numeroRecu}</p>}
                    {p.motifRejet && <p className="text-[13px] font-semibold text-rouge">Motif : {p.motifRejet}</p>}
                  </li>
                ))}
              </ul>
            </section>
          )}
        </div>

        <div className="space-y-5">
          {declare && (
            <Message type="succes">Paiement déclaré. Vous recevrez votre reçu par e-mail dès que le trésorier l&apos;aura validé.</Message>
          )}
          {m.disponible > 0 ? (
            <Payer
              key={m.paiements.length}
              m={m}
              apres={(maj) => {
                remplacer(maj);
                setDeclare(true);
              }}
            />
          ) : m.statut === "SOLDE" ? (
            <Message type="succes">Cotisation soldée. Merci !</Message>
          ) : m.statut === "EN_ATTENTE" ? (
            <Message type="attente">Votre paiement est en attente de validation par le trésorier.</Message>
          ) : (
            <Message type="info">Cette cotisation est clôturée. Pour toute question, contactez le trésorier.</Message>
          )}
        </div>
      </div>
    </>
  );
}
