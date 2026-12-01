"use client";

import { useState, type FormEvent } from "react";
import { api, ErreurApi } from "@/lib/api";
import { Champ, Message } from "./ui";

/** Changement de mot de passe avec l'actuel (espace étudiant et portail du bureau). */
export function FormulaireMotDePasse() {
  const [actuel, setActuel] = useState("");
  const [nouveau, setNouveau] = useState("");
  const [erreur, setErreur] = useState<ErreurApi | null>(null);
  const [fait, setFait] = useState(false);
  const [envoi, setEnvoi] = useState(false);

  async function envoyer(e: FormEvent) {
    e.preventDefault();
    setEnvoi(true);
    setErreur(null);
    setFait(false);
    try {
      await api("/compte/mot-de-passe", "PUT", { actuel, nouveau });
      setFait(true);
      setActuel("");
      setNouveau("");
    } catch (err) {
      setErreur(err as ErreurApi);
    } finally {
      setEnvoi(false);
    }
  }

  return (
    <form onSubmit={envoyer} className="carte max-w-lg space-y-4">
      {erreur && !erreur.champ("actuel") && !erreur.champ("nouveau") && <Message type="erreur">{erreur.message}</Message>}
      {fait && <Message type="succes">Mot de passe changé.</Message>}
      <Champ libelle="Mot de passe actuel" erreur={erreur?.champ("actuel")}>
        <input
          className="champ"
          type="password"
          autoComplete="current-password"
          value={actuel}
          onChange={(e) => setActuel(e.target.value)}
          aria-invalid={!!erreur?.champ("actuel")}
          required
        />
      </Champ>
      <Champ libelle="Nouveau mot de passe" erreur={erreur?.champ("nouveau")} aide="10 caractères minimum, dont une lettre et un chiffre.">
        <input
          className="champ"
          type="password"
          autoComplete="new-password"
          value={nouveau}
          onChange={(e) => setNouveau(e.target.value)}
          aria-invalid={!!erreur?.champ("nouveau")}
          required
        />
      </Champ>
      <button type="submit" className="bouton-primaire" disabled={envoi}>
        {envoi ? "Enregistrement…" : "Changer le mot de passe"}
      </button>
    </form>
  );
}
