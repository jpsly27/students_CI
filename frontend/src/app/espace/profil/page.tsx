"use client";

import { useState, type FormEvent } from "react";
import { AUTRE_ETABLISSEMENT, ChampsProfil, corpsProfil, type ValeursProfil } from "@/components/ChampsProfil";
import { useSession } from "@/components/session";
import { EnTetePage, Info, Message, Squelette } from "@/components/ui";
import { api, ErreurApi } from "@/lib/api";
import { date } from "@/lib/format";
import type { Fiche, ReferentielsPublics } from "@/lib/types";
import { useDonnees } from "@/lib/useDonnees";

function valeurs(fiche: Fiche): ValeursProfil {
  return {
    telephone: fiche.telephone,
    etablissementId: fiche.etablissementId ?? AUTRE_ETABLISSEMENT,
    etablissementAutre: fiche.etablissementAutre ?? "",
    filiere: fiche.filiere,
    niveau: fiche.niveau,
    ville: fiche.ville,
    contactUrgenceNom: fiche.contactUrgenceNom ?? "",
    contactUrgenceTelephone: fiche.contactUrgenceTelephone ?? "",
  };
}

function Formulaire({ fiche, referentiels }: { fiche: Fiche; referentiels: ReferentielsPublics }) {
  const { recharger } = useSession();
  const [profil, setProfil] = useState(() => valeurs(fiche));
  const [erreur, setErreur] = useState<ErreurApi | null>(null);
  const [enregistre, setEnregistre] = useState(false);
  const [envoi, setEnvoi] = useState(false);

  async function enregistrer(e: FormEvent) {
    e.preventDefault();
    setEnvoi(true);
    setErreur(null);
    setEnregistre(false);
    try {
      await api<Fiche>("/espace/profil", "PUT", corpsProfil(profil));
      setEnregistre(true);
      recharger();
    } catch (err) {
      setErreur(err as ErreurApi);
    } finally {
      setEnvoi(false);
    }
  }

  return (
    <form onSubmit={enregistrer} className="carte space-y-5" noValidate>
      {erreur && <Message type="erreur">{erreur.message}</Message>}
      {enregistre && <Message type="succes">Profil enregistré.</Message>}
      <ChampsProfil
        valeurs={profil}
        changer={(champ, valeur) => setProfil({ ...profil, [champ]: valeur })}
        etablissements={referentiels.etablissements}
        niveaux={referentiels.niveaux}
        erreur={erreur}
      />
      <button type="submit" className="bouton-primaire" disabled={envoi}>
        {envoi ? "Enregistrement…" : "Enregistrer"}
      </button>
    </form>
  );
}

export default function Profil() {
  const { moi } = useSession();
  const fiche = moi.etudiant!;
  const { donnees: ref, erreur } = useDonnees<ReferentielsPublics>("/public/referentiels");

  return (
    <>
      <EnTetePage titre="Mon profil" sousTitre="Gardez vos coordonnées à jour : le bureau s'en sert pour vous joindre." />
      <div className="grid gap-5 lg:grid-cols-[1fr_2fr]">
        <section className="carte h-fit">
          <h2 className="text-lg font-bold text-encre">Identité</h2>
          <dl className="mt-4 grid gap-4">
            <Info libelle="Nom et prénoms">
              {fiche.prenoms} {fiche.nom}
            </Info>
            <Info libelle="Sexe">{fiche.sexe === "F" ? "Femme" : "Homme"}</Info>
            <Info libelle="Date de naissance">{date(fiche.dateNaissance)}</Info>
            <Info libelle="E-mail">{fiche.email}</Info>
          </dl>
          <p className="mt-4 text-[13px] text-encre-douce">Une erreur ? Le bureau peut corriger votre identité.</p>
        </section>
        {erreur ? <Message type="erreur">{erreur.message}</Message> : ref ? <Formulaire fiche={fiche} referentiels={ref} /> : <Squelette lignes={5} />}
      </div>
    </>
  );
}
