"use client";

import type { ErreurApi } from "@/lib/api";
import type { CodeLibelle, Etablissement } from "@/lib/types";
import { Champ } from "./ui";

/** Valeur spéciale du choix d'établissement : établissement saisi en clair. */
export const AUTRE_ETABLISSEMENT = "__autre";

export interface ValeursProfil {
  telephone: string;
  etablissementId: string;
  etablissementAutre: string;
  filiere: string;
  niveau: string;
  ville: string;
  contactUrgenceNom: string;
  contactUrgenceTelephone: string;
}

export function corpsProfil(v: ValeursProfil) {
  const autre = v.etablissementId === AUTRE_ETABLISSEMENT;
  return {
    telephone: v.telephone,
    etablissementId: autre ? null : v.etablissementId || null,
    etablissementAutre: autre ? v.etablissementAutre : null,
    filiere: v.filiere,
    niveau: v.niveau || null,
    ville: v.ville,
    contactUrgenceNom: v.contactUrgenceNom || null,
    contactUrgenceTelephone: v.contactUrgenceTelephone || null,
  };
}

/** Champs du profil que l'étudiant modifie lui-même (inscription et page Profil). */
export function ChampsProfil({
  valeurs,
  changer,
  etablissements,
  niveaux,
  erreur,
}: {
  valeurs: ValeursProfil;
  changer: (champ: keyof ValeursProfil, valeur: string) => void;
  etablissements: Etablissement[];
  niveaux: CodeLibelle[];
  erreur: ErreurApi | null;
}) {
  const e = (champ: string) => erreur?.champ(champ);
  const autre = valeurs.etablissementId === AUTRE_ETABLISSEMENT;
  // Rien de choisi : le serveur signale l'établissement en clair manquant ; on le montre sur la liste.
  const erreurEtablissement =
    e("etablissementId") ?? (!autre && e("etablissementAutre") ? "Choisissez votre établissement dans la liste." : undefined);
  return (
    <div className="grid gap-4 sm:grid-cols-2">
      <Champ libelle="Téléphone (WhatsApp)" erreur={e("telephone")} aide="Numéro sénégalais ou ivoirien.">
        <input
          className="champ"
          type="tel"
          inputMode="tel"
          autoComplete="tel"
          value={valeurs.telephone}
          onChange={(ev) => changer("telephone", ev.target.value)}
          placeholder="77 123 45 67"
          aria-invalid={!!e("telephone")}
        />
      </Champ>
      <Champ libelle="Ville de résidence au Sénégal" erreur={e("ville")}>
        <input
          className="champ"
          value={valeurs.ville}
          onChange={(ev) => changer("ville", ev.target.value)}
          placeholder="Dakar"
          aria-invalid={!!e("ville")}
        />
      </Champ>
      <Champ libelle="Université ou école" erreur={erreurEtablissement} className="sm:col-span-2">
        <select
          className="champ"
          value={valeurs.etablissementId}
          onChange={(ev) => changer("etablissementId", ev.target.value)}
          aria-invalid={!!erreurEtablissement}
        >
          <option value="">Choisissez votre établissement</option>
          {etablissements.map((et) => (
            <option key={et.id} value={et.id}>
              {et.libelle}
              {et.ville ? ` · ${et.ville}` : ""}
            </option>
          ))}
          <option value={AUTRE_ETABLISSEMENT}>Mon établissement n&apos;est pas dans la liste</option>
        </select>
      </Champ>
      {autre && (
        <Champ libelle="Nom de l'établissement" erreur={e("etablissementAutre")} className="sm:col-span-2">
          <input
            className="champ"
            value={valeurs.etablissementAutre}
            onChange={(ev) => changer("etablissementAutre", ev.target.value)}
            aria-invalid={!!e("etablissementAutre")}
          />
        </Champ>
      )}
      <Champ libelle="Filière" erreur={e("filiere")}>
        <input
          className="champ"
          value={valeurs.filiere}
          onChange={(ev) => changer("filiere", ev.target.value)}
          placeholder="Sciences économiques"
          aria-invalid={!!e("filiere")}
        />
      </Champ>
      <Champ libelle="Niveau d'études" erreur={e("niveau")}>
        <select
          className="champ"
          value={valeurs.niveau}
          onChange={(ev) => changer("niveau", ev.target.value)}
          aria-invalid={!!e("niveau")}
        >
          <option value="">Choisissez</option>
          {niveaux.map((n) => (
            <option key={n.code} value={n.code}>
              {n.libelle}
            </option>
          ))}
        </select>
      </Champ>
      <Champ libelle="Contact d'urgence : nom" erreur={e("contactUrgenceNom")} facultatif>
        <input
          className="champ"
          value={valeurs.contactUrgenceNom}
          onChange={(ev) => changer("contactUrgenceNom", ev.target.value)}
          aria-invalid={!!e("contactUrgenceNom")}
        />
      </Champ>
      <Champ libelle="Contact d'urgence : téléphone" erreur={e("contactUrgenceTelephone")} facultatif>
        <input
          className="champ"
          type="tel"
          inputMode="tel"
          value={valeurs.contactUrgenceTelephone}
          onChange={(ev) => changer("contactUrgenceTelephone", ev.target.value)}
          aria-invalid={!!e("contactUrgenceTelephone")}
        />
      </Champ>
    </div>
  );
}
