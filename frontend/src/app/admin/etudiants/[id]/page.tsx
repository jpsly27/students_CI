"use client";

import { ArrowLeft, BadgeCheck, Ban, PencilLine, RotateCcw, XCircle } from "lucide-react";
import Link from "next/link";
import { useParams } from "next/navigation";
import { useState, type FormEvent } from "react";
import { useSession } from "@/components/session";
import { BadgeStatut, Champ, EnTetePage, Info, Message, Pastille, Squelette } from "@/components/ui";
import { api, ErreurApi } from "@/lib/api";
import { date, dateHeure, telephone } from "@/lib/format";
import { peut } from "@/lib/permissions";
import type { Fiche } from "@/lib/types";
import { useDonnees } from "@/lib/useDonnees";

type Panneau = null | "refus" | "identite" | "desactivation";

function FormulaireIdentite({ fiche, enregistrer, annuler }: {
  fiche: Fiche;
  enregistrer: (corps: object) => Promise<ErreurApi | null>;
  annuler: () => void;
}) {
  const [v, setV] = useState({ nom: fiche.nom, prenoms: fiche.prenoms, sexe: fiche.sexe, dateNaissance: fiche.dateNaissance });
  const [erreur, setErreur] = useState<ErreurApi | null>(null);

  async function envoyer(e: FormEvent) {
    e.preventDefault();
    setErreur(await enregistrer(v));
  }

  return (
    <form onSubmit={envoyer} className="mt-4 grid gap-4 sm:grid-cols-2">
      <Champ libelle="Prénoms" erreur={erreur?.champ("prenoms")}>
        <input className="champ" value={v.prenoms} onChange={(e) => setV({ ...v, prenoms: e.target.value })} />
      </Champ>
      <Champ libelle="Nom" erreur={erreur?.champ("nom")}>
        <input className="champ" value={v.nom} onChange={(e) => setV({ ...v, nom: e.target.value })} />
      </Champ>
      <Champ libelle="Sexe" erreur={erreur?.champ("sexe")}>
        <select className="champ" value={v.sexe} onChange={(e) => setV({ ...v, sexe: e.target.value as "F" | "M" })}>
          <option value="F">Femme</option>
          <option value="M">Homme</option>
        </select>
      </Champ>
      <Champ libelle="Date de naissance" erreur={erreur?.champ("dateNaissance")}>
        <input className="champ" type="date" value={v.dateNaissance} onChange={(e) => setV({ ...v, dateNaissance: e.target.value })} />
      </Champ>
      {erreur && !Object.keys(erreur.details).length && (
        <div className="sm:col-span-2">
          <Message type="erreur">{erreur.message}</Message>
        </div>
      )}
      <div className="flex gap-2 sm:col-span-2">
        <button type="submit" className="bouton-primaire">Enregistrer</button>
        <button type="button" className="bouton-secondaire" onClick={annuler}>Annuler</button>
      </div>
    </form>
  );
}

export default function FicheEtudiant() {
  const { id } = useParams<{ id: string }>();
  const { moi } = useSession();
  const { donnees: fiche, erreur, remplacer } = useDonnees<Fiche>(`/admin/etudiants/${id}`);
  const [panneau, setPanneau] = useState<Panneau>(null);
  const [motif, setMotif] = useState("");
  const [erreurAction, setErreurAction] = useState<ErreurApi | null>(null);
  const [succes, setSucces] = useState<string | null>(null);
  const [envoi, setEnvoi] = useState(false);

  if (erreur) return <Message type="erreur">{erreur.message}</Message>;
  if (!fiche) return <Squelette lignes={6} />;

  const peutValider = peut(moi, "VALIDER_INSCRIPTIONS");
  const peutModifier = peut(moi, "MODIFIER_ETUDIANTS");
  const estMoi = fiche.compteId === moi.compte.id;

  async function agir(chemin: string, corps: object | undefined, message: string, methode: "POST" | "PUT" = "POST") {
    setEnvoi(true);
    setErreurAction(null);
    setSucces(null);
    try {
      remplacer(await api<Fiche>(`/admin/etudiants/${id}${chemin}`, methode, corps ?? {}));
      setSucces(message);
      setPanneau(null);
      setMotif("");
      return null;
    } catch (err) {
      setErreurAction(err as ErreurApi);
      return err as ErreurApi;
    } finally {
      setEnvoi(false);
    }
  }

  return (
    <>
      <Link href="/admin/etudiants" className="lien mb-4 inline-flex items-center gap-1 text-sm">
        <ArrowLeft className="size-4" aria-hidden /> Étudiants
      </Link>
      <EnTetePage
        titre={`${fiche.prenoms} ${fiche.nom}`}
        sousTitre={
          <span className="flex flex-wrap items-center gap-2">
            <BadgeStatut statut={fiche.statut} libelle={fiche.statutLibelle} />
            {fiche.matricule && <span className="font-mono text-[15px] font-semibold text-encre">{fiche.matricule}</span>}
            {!fiche.emailConfirme && <Pastille teinte="orange">E-mail à confirmer</Pastille>}
            {!fiche.compteActif && <Pastille teinte="rouge">Compte désactivé</Pastille>}
            {fiche.roleBureau && <Pastille teinte="vert">Membre du bureau</Pastille>}
          </span>
        }
      />

      <div className="space-y-5">
        {succes && <Message type="succes">{succes}</Message>}
        {erreurAction && panneau !== "identite" && <Message type="erreur">{erreurAction.message}</Message>}

        {peutValider && fiche.statut !== "ACTIF" && (
          <section className="carte border-orange/40 bg-orange-doux/40">
            <h2 className="text-lg font-bold text-encre">Adhésion</h2>
            {fiche.statut === "REFUSE" && <p className="mt-1 text-[15px] text-encre-douce">Refusée. Motif : {fiche.motifRefus}</p>}
            {!fiche.emailConfirme && (
              <p className="mt-1 text-[15px] text-encre-douce">
                L&apos;étudiant doit d&apos;abord confirmer son adresse e-mail avant que vous puissiez valider son adhésion.
              </p>
            )}
            <div className="mt-4 flex flex-wrap gap-2">
              <button
                type="button"
                className="bouton-primaire"
                disabled={envoi || !fiche.emailConfirme || !fiche.compteActif}
                onClick={() => agir("/validation", undefined, "Adhésion validée : le matricule a été envoyé à l'étudiant par e-mail.")}
              >
                <BadgeCheck className="size-5" aria-hidden />
                Valider et attribuer le matricule
              </button>
              {fiche.statut === "EN_ATTENTE" && (
                <button type="button" className="bouton-danger" onClick={() => setPanneau(panneau === "refus" ? null : "refus")}>
                  <XCircle className="size-5" aria-hidden />
                  Refuser
                </button>
              )}
            </div>
            {panneau === "refus" && (
              <form
                className="mt-4 space-y-3"
                onSubmit={(e) => {
                  e.preventDefault();
                  agir("/refus", { motif }, "Adhésion refusée : l'étudiant a reçu le motif par e-mail.");
                }}
              >
                <Champ libelle="Motif du refus" aide="Envoyé à l'étudiant par e-mail." erreur={erreurAction?.champ("motif")}>
                  <textarea className="champ min-h-24" value={motif} onChange={(e) => setMotif(e.target.value)} maxLength={500} />
                </Champ>
                <button type="submit" className="bouton-danger" disabled={envoi || !motif.trim()}>
                  Confirmer le refus
                </button>
              </form>
            )}
          </section>
        )}

        <div className="grid gap-5 lg:grid-cols-2">
          <section className="carte">
            <div className="flex items-center justify-between gap-3">
              <h2 className="text-lg font-bold text-encre">Identité</h2>
              {peutModifier && panneau !== "identite" && (
                <button type="button" className="lien inline-flex items-center gap-1 text-sm" onClick={() => setPanneau("identite")}>
                  <PencilLine className="size-4" aria-hidden /> Corriger
                </button>
              )}
            </div>
            {panneau === "identite" ? (
              <FormulaireIdentite
                fiche={fiche}
                annuler={() => setPanneau(null)}
                enregistrer={(corps) => agir("/identite", corps, "Identité corrigée.", "PUT")}
              />
            ) : (
              <dl className="mt-4 grid gap-4 sm:grid-cols-2">
                <Info libelle="Prénoms">{fiche.prenoms}</Info>
                <Info libelle="Nom">{fiche.nom}</Info>
                <Info libelle="Sexe">{fiche.sexe === "F" ? "Femme" : "Homme"}</Info>
                <Info libelle="Date de naissance">{date(fiche.dateNaissance)}</Info>
              </dl>
            )}
          </section>

          <section className="carte">
            <h2 className="text-lg font-bold text-encre">Études et contact</h2>
            <dl className="mt-4 grid gap-4 sm:grid-cols-2">
              <Info libelle="Établissement">{fiche.etablissement}</Info>
              <Info libelle="Filière et niveau">
                {fiche.filiere} · {fiche.niveauLibelle}
              </Info>
              <Info libelle="Ville">{fiche.ville}</Info>
              <Info libelle="Téléphone">
                <a className="lien" href={`https://wa.me/${fiche.telephone.replace(/^\+/, "")}`} target="_blank" rel="noreferrer">
                  {telephone(fiche.telephone)}
                </a>
              </Info>
              <Info libelle="E-mail">{fiche.email}</Info>
              <Info libelle="Contact d'urgence">
                {fiche.contactUrgenceNom ? `${fiche.contactUrgenceNom} · ${telephone(fiche.contactUrgenceTelephone)}` : "—"}
              </Info>
            </dl>
          </section>
        </div>

        <section className="carte">
          <h2 className="text-lg font-bold text-encre">Compte</h2>
          <dl className="mt-4 grid gap-4 sm:grid-cols-3">
            <Info libelle="Inscrit le">{date(fiche.creeLe)}</Info>
            <Info libelle="Membre depuis">{date(fiche.adhesionLe)}</Info>
            <Info libelle="Dernière connexion">{dateHeure(fiche.derniereConnexion)}</Info>
          </dl>
          {peutModifier && !estMoi && (
            <div className="mt-5 border-t border-ligne pt-4">
              {fiche.compteActif ? (
                panneau === "desactivation" ? (
                  <div className="flex flex-wrap items-center gap-2">
                    <span className="text-[15px] text-encre">Il ne pourra plus se connecter ; son matricule reste réservé.</span>
                    <button
                      type="button"
                      className="bouton-danger"
                      disabled={envoi}
                      onClick={() => agir("/desactivation", undefined, "Compte désactivé : ses sessions sont fermées.")}
                    >
                      Confirmer la désactivation
                    </button>
                    <button type="button" className="bouton-secondaire" onClick={() => setPanneau(null)}>
                      Annuler
                    </button>
                  </div>
                ) : (
                  <button type="button" className="bouton-danger" onClick={() => setPanneau("desactivation")}>
                    <Ban className="size-5" aria-hidden /> Désactiver le compte
                  </button>
                )
              ) : (
                <button
                  type="button"
                  className="bouton-secondaire"
                  disabled={envoi}
                  onClick={() => agir("/reactivation", undefined, "Compte réactivé.")}
                >
                  <RotateCcw className="size-5" aria-hidden /> Réactiver le compte
                </button>
              )}
            </div>
          )}
        </section>
      </div>
    </>
  );
}
