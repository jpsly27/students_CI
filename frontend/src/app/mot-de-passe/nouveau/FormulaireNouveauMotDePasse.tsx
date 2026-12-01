"use client";

import Link from "next/link";
import { useSearchParams } from "next/navigation";
import { useState, type FormEvent } from "react";
import { Champ, Message } from "@/components/ui";
import { api, ErreurApi } from "@/lib/api";

export function FormulaireNouveauMotDePasse() {
  const jeton = useSearchParams().get("jeton") ?? "";
  const [motDePasse, setMotDePasse] = useState("");
  const [confirmation, setConfirmation] = useState("");
  const [fait, setFait] = useState(false);
  const [erreur, setErreur] = useState<ErreurApi | null>(null);
  const [envoi, setEnvoi] = useState(false);
  const differents = confirmation.length > 0 && confirmation !== motDePasse;

  async function envoyer(e: FormEvent) {
    e.preventDefault();
    if (differents) return;
    setEnvoi(true);
    setErreur(null);
    try {
      await api("/auth/password/reset", "POST", { jeton, motDePasse });
      setFait(true);
    } catch (err) {
      setErreur(err as ErreurApi);
    } finally {
      setEnvoi(false);
    }
  }

  return (
    <div className="carte">
      <h1 className="text-2xl font-extrabold text-encre">Nouveau mot de passe</h1>
      {fait ? (
        <div className="mt-5 space-y-4">
          <Message type="succes">Mot de passe changé. Vos autres appareils ont été déconnectés.</Message>
          <Link href="/connexion" className="bouton-primaire w-full">
            Se connecter
          </Link>
        </div>
      ) : (
        <form onSubmit={envoyer} className="mt-5 space-y-4">
          {erreur && (
            <Message type="erreur">
              {erreur.message}{" "}
              {erreur.code === "LIEN_INVALIDE" && (
                <Link href="/mot-de-passe/oublie" className="underline">
                  Demander un nouveau lien
                </Link>
              )}
            </Message>
          )}
          <Champ libelle="Nouveau mot de passe" erreur={erreur?.champ("motDePasse")} aide="10 caractères minimum, dont une lettre et un chiffre.">
            <input
              className="champ"
              type="password"
              autoComplete="new-password"
              value={motDePasse}
              onChange={(e) => setMotDePasse(e.target.value)}
              required
            />
          </Champ>
          <Champ libelle="Confirmez le mot de passe" erreur={differents ? "Les deux mots de passe diffèrent." : undefined}>
            <input
              className="champ"
              type="password"
              autoComplete="new-password"
              value={confirmation}
              onChange={(e) => setConfirmation(e.target.value)}
              aria-invalid={differents}
              required
            />
          </Champ>
          <button type="submit" className="bouton-primaire w-full" disabled={envoi || !jeton || differents}>
            {envoi ? "Enregistrement…" : "Enregistrer"}
          </button>
        </form>
      )}
    </div>
  );
}
