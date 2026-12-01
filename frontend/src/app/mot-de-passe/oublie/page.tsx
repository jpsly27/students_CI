"use client";

import Link from "next/link";
import { useState, type FormEvent } from "react";
import { CadrePublic } from "@/components/CadrePublic";
import { Champ, Message } from "@/components/ui";
import { api, ErreurApi } from "@/lib/api";

export default function MotDePasseOublie() {
  const [identifiant, setIdentifiant] = useState("");
  const [envoye, setEnvoye] = useState(false);
  const [erreur, setErreur] = useState<ErreurApi | null>(null);
  const [envoi, setEnvoi] = useState(false);

  async function envoyer(e: FormEvent) {
    e.preventDefault();
    setEnvoi(true);
    setErreur(null);
    try {
      await api("/auth/password/forgot", "POST", { identifiant });
      setEnvoye(true);
    } catch (err) {
      setErreur(err as ErreurApi);
    } finally {
      setEnvoi(false);
    }
  }

  return (
    <CadrePublic>
      <div className="carte">
        <h1 className="text-2xl font-extrabold text-encre">Mot de passe oublié</h1>
        {envoye ? (
          <div className="mt-5 space-y-4">
            <Message type="succes">
              Si un compte correspond, un lien vient de partir vers son adresse e-mail. Il est valable 30 minutes.
            </Message>
            <Link href="/connexion" className="lien text-sm">
              Retour à la connexion
            </Link>
          </div>
        ) : (
          <form onSubmit={envoyer} className="mt-5 space-y-4">
            <p className="text-[15px] text-encre-douce">Nous vous envoyons un lien pour choisir un nouveau mot de passe.</p>
            {erreur && <Message type="erreur">{erreur.message}</Message>}
            <Champ libelle="E-mail ou matricule" erreur={erreur?.champ("identifiant")}>
              <input
                className="champ"
                value={identifiant}
                onChange={(e) => setIdentifiant(e.target.value)}
                autoComplete="username"
                autoCapitalize="none"
                required
              />
            </Champ>
            <button type="submit" className="bouton-primaire w-full" disabled={envoi}>
              {envoi ? "Envoi…" : "Recevoir le lien"}
            </button>
          </form>
        )}
      </div>
    </CadrePublic>
  );
}
