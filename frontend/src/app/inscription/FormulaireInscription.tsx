"use client";

import Link from "next/link";
import { useRouter } from "next/navigation";
import { useState, type FormEvent, type ReactNode } from "react";
import { ChampsProfil, corpsProfil, type ValeursProfil } from "@/components/ChampsProfil";
import { Champ, Message, Squelette } from "@/components/ui";
import { api, ErreurApi } from "@/lib/api";
import type { ReferentielsPublics } from "@/lib/types";
import { useDonnees, viderCacheDonnees } from "@/lib/useDonnees";

function Section({ titre, children }: { titre: string; children: ReactNode }) {
  return (
    <fieldset className="carte">
      <legend className="sr-only">{titre}</legend>
      <h2 className="mb-4 text-[17px] font-bold text-encre" aria-hidden>
        {titre}
      </h2>
      {children}
    </fieldset>
  );
}

export function FormulaireInscription() {
  const router = useRouter();
  const { donnees: ref, erreur: erreurRef } = useDonnees<ReferentielsPublics>("/public/referentiels");
  const [identite, setIdentite] = useState({ nom: "", prenoms: "", sexe: "", dateNaissance: "" });
  const [compte, setCompte] = useState({ email: "", motDePasse: "" });
  const [profil, setProfil] = useState<ValeursProfil>({
    telephone: "",
    etablissementId: "",
    etablissementAutre: "",
    filiere: "",
    niveau: "",
    ville: "",
    contactUrgenceNom: "",
    contactUrgenceTelephone: "",
  });
  const [consentement, setConsentement] = useState(false);
  const [erreur, setErreur] = useState<ErreurApi | null>(null);
  const [envoi, setEnvoi] = useState(false);

  if (erreurRef) return <Message type="erreur">{erreurRef.message}</Message>;
  if (!ref) return <Squelette lignes={6} />;

  const e = (champ: string) => erreur?.champ(champ);

  async function envoyer(ev: FormEvent) {
    ev.preventDefault();
    setEnvoi(true);
    setErreur(null);
    try {
      await api("/public/inscriptions", "POST", {
        ...compte,
        ...identite,
        sexe: identite.sexe || null,
        dateNaissance: identite.dateNaissance || null,
        ...corpsProfil(profil),
        consentement,
      });
      viderCacheDonnees();
      router.replace("/espace");
    } catch (err) {
      setErreur(err as ErreurApi);
      window.scrollTo({ top: 0, behavior: "smooth" });
    } finally {
      setEnvoi(false);
    }
  }

  return (
    <form onSubmit={envoyer} className="space-y-5" noValidate>
      {erreur && <Message type="erreur">{erreur.message}</Message>}

      <Section titre="Identité">
        <div className="grid gap-4 sm:grid-cols-2">
          <Champ libelle="Prénoms" erreur={e("prenoms")}>
            <input
              className="champ"
              autoComplete="given-name"
              value={identite.prenoms}
              onChange={(ev) => setIdentite({ ...identite, prenoms: ev.target.value })}
              aria-invalid={!!e("prenoms")}
            />
          </Champ>
          <Champ libelle="Nom" erreur={e("nom")}>
            <input
              className="champ"
              autoComplete="family-name"
              value={identite.nom}
              onChange={(ev) => setIdentite({ ...identite, nom: ev.target.value })}
              aria-invalid={!!e("nom")}
            />
          </Champ>
          <Champ libelle="Date de naissance" erreur={e("dateNaissance")}>
            <input
              className="champ"
              type="date"
              autoComplete="bday"
              value={identite.dateNaissance}
              onChange={(ev) => setIdentite({ ...identite, dateNaissance: ev.target.value })}
              aria-invalid={!!e("dateNaissance")}
            />
          </Champ>
          <div className="flex flex-col gap-1.5">
            <span className="text-sm font-semibold text-encre" id="sexe">
              Sexe
            </span>
            <div className="flex gap-2" role="radiogroup" aria-labelledby="sexe">
              {ref.sexes.map((s) => (
                <label
                  key={s.code}
                  className={`flex min-h-11 flex-1 cursor-pointer items-center justify-center rounded-lg border text-[15px] font-semibold ${
                    identite.sexe === s.code ? "border-primaire bg-primaire-doux text-primaire" : "border-ligne-forte bg-surface"
                  }`}
                >
                  <input
                    type="radio"
                    name="sexe"
                    value={s.code}
                    className="sr-only"
                    checked={identite.sexe === s.code}
                    onChange={() => setIdentite({ ...identite, sexe: s.code })}
                  />
                  {s.libelle}
                </label>
              ))}
            </div>
            {e("sexe") && <span className="text-[13px] font-semibold text-rouge">{e("sexe")}</span>}
          </div>
        </div>
      </Section>

      <Section titre="Études et contact">
        <ChampsProfil
          valeurs={profil}
          changer={(champ, valeur) => setProfil({ ...profil, [champ]: valeur })}
          etablissements={ref.etablissements}
          niveaux={ref.niveaux}
          erreur={erreur}
        />
      </Section>

      <Section titre="Connexion">
        <div className="grid gap-4 sm:grid-cols-2">
          <Champ libelle="Adresse e-mail" erreur={e("email")} aide="Vous y recevrez votre matricule.">
            <input
              className="champ"
              type="email"
              autoComplete="email"
              autoCapitalize="none"
              value={compte.email}
              onChange={(ev) => setCompte({ ...compte, email: ev.target.value })}
              aria-invalid={!!e("email")}
            />
          </Champ>
          <Champ libelle="Mot de passe" erreur={e("motDePasse")} aide="10 caractères minimum, dont une lettre et un chiffre.">
            <input
              className="champ"
              type="password"
              autoComplete="new-password"
              value={compte.motDePasse}
              onChange={(ev) => setCompte({ ...compte, motDePasse: ev.target.value })}
              aria-invalid={!!e("motDePasse")}
            />
          </Champ>
        </div>
      </Section>

      <div className="carte space-y-4">
        <label className="flex items-start gap-3 text-[15px]">
          <input
            type="checkbox"
            className="mt-1 size-5 shrink-0 accent-[var(--primaire)]"
            checked={consentement}
            onChange={(ev) => setConsentement(ev.target.checked)}
          />
          <span>
            J&apos;accepte que l&apos;association conserve ces informations pour gérer mon adhésion, selon sa{" "}
            <Link href="/confidentialite" className="lien" target="_blank">
              politique de confidentialité
            </Link>
            .
          </span>
        </label>
        {e("consentement") && <p className="text-[13px] font-semibold text-rouge">{e("consentement")}</p>}
        <button type="submit" className="bouton-primaire w-full sm:w-auto" disabled={envoi}>
          {envoi ? "Création du compte…" : "Créer mon compte"}
        </button>
      </div>
    </form>
  );
}
