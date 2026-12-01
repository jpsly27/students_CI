"use client";

import { Eye, EyeOff, ShieldCheck } from "lucide-react";
import Link from "next/link";
import { useRouter, useSearchParams } from "next/navigation";
import { useState, type FormEvent } from "react";
import { Champ, Message } from "@/components/ui";
import { api, ErreurApi } from "@/lib/api";
import type { Connexion, Moi } from "@/lib/types";
import { viderCacheDonnees } from "@/lib/useDonnees";

/** Seuls les chemins internes sont suivis après la connexion (pas de redirection vers un autre site). */
function destination(suite: string | null, moi: Moi): string {
  if (suite && suite.startsWith("/") && !suite.startsWith("//")) return suite;
  return moi.bureau ? "/admin" : "/espace";
}

export function FormulaireConnexion() {
  const router = useRouter();
  const suite = useSearchParams().get("suite");
  const [identifiant, setIdentifiant] = useState("");
  const [motDePasse, setMotDePasse] = useState("");
  const [visible, setVisible] = useState(false);
  const [emailMasque, setEmailMasque] = useState<string | null>(null);
  const [code, setCode] = useState("");
  const [erreur, setErreur] = useState<ErreurApi | null>(null);
  const [info, setInfo] = useState<string | null>(null);
  const [envoi, setEnvoi] = useState(false);

  function entrer(moi: Moi) {
    viderCacheDonnees();
    router.replace(destination(suite, moi));
  }

  async function connecter(e: FormEvent) {
    e.preventDefault();
    setEnvoi(true);
    setErreur(null);
    try {
      const reponse = await api<Connexion>("/auth/login", "POST", { identifiant, motDePasse });
      if (reponse.etape === "CODE_REQUIS") {
        setEmailMasque(reponse.emailMasque);
        setInfo(null);
      } else if (reponse.moi) {
        entrer(reponse.moi);
      }
    } catch (err) {
      setErreur(err as ErreurApi);
    } finally {
      setEnvoi(false);
    }
  }

  async function verifierCode(e: FormEvent) {
    e.preventDefault();
    setEnvoi(true);
    setErreur(null);
    try {
      entrer(await api<Moi>("/auth/login/code", "POST", { code }));
    } catch (err) {
      const erreurApi = err as ErreurApi;
      if (erreurApi.code === "CODE_EXPIRE") {
        setEmailMasque(null);
        setCode("");
      }
      setErreur(erreurApi);
    } finally {
      setEnvoi(false);
    }
  }

  async function renvoyer() {
    setErreur(null);
    try {
      await api("/auth/login/code/renvoi", "POST");
      setInfo("Nouveau code envoyé : l'ancien ne fonctionne plus.");
    } catch (err) {
      setErreur(err as ErreurApi);
    }
  }

  if (emailMasque) {
    return (
      <div className="carte">
        <span className="inline-flex size-11 items-center justify-center rounded-full bg-primaire-doux text-primaire">
          <ShieldCheck className="size-6" aria-hidden />
        </span>
        <h1 className="mt-4 text-2xl font-extrabold text-encre">Code de connexion</h1>
        <p className="mt-2 text-[15px] text-encre-douce">
          Accès au portail du bureau : saisissez le code à 6 chiffres envoyé à <strong className="text-encre">{emailMasque}</strong>.
          Il est valable 10 minutes.
        </p>
        <form onSubmit={verifierCode} className="mt-6 space-y-4">
          {erreur && <Message type="erreur">{erreur.message}</Message>}
          {info && <Message type="succes">{info}</Message>}
          <Champ libelle="Code reçu par e-mail">
            <input
              className="champ text-center font-mono text-2xl tracking-[0.4em]"
              value={code}
              onChange={(e) => setCode(e.target.value.replace(/\D/g, "").slice(0, 6))}
              inputMode="numeric"
              autoComplete="one-time-code"
              autoFocus
              required
              aria-invalid={erreur?.code === "CODE_INVALIDE"}
            />
          </Champ>
          <button type="submit" className="bouton-primaire w-full" disabled={envoi || code.length !== 6}>
            {envoi ? "Vérification…" : "Valider le code"}
          </button>
          <button type="button" onClick={renvoyer} className="lien block w-full text-center text-sm">
            Renvoyer un code
          </button>
        </form>
      </div>
    );
  }

  return (
    <div className="carte">
      <h1 className="text-2xl font-extrabold text-encre">Connexion</h1>
      <p className="mt-1 text-[15px] text-encre-douce">Avec votre adresse e-mail ou votre matricule.</p>
      <form onSubmit={connecter} className="mt-6 space-y-4">
        {erreur && <Message type="erreur">{erreur.message}</Message>}
        <Champ libelle="E-mail ou matricule" erreur={erreur?.champ("identifiant")}>
          <input
            className="champ"
            value={identifiant}
            onChange={(e) => setIdentifiant(e.target.value)}
            autoComplete="username"
            autoCapitalize="none"
            placeholder="prenom.nom@exemple.com"
            required
          />
        </Champ>
        <Champ libelle="Mot de passe" erreur={erreur?.champ("motDePasse")}>
          <div className="relative">
            <input
              className="champ pr-12"
              type={visible ? "text" : "password"}
              value={motDePasse}
              onChange={(e) => setMotDePasse(e.target.value)}
              autoComplete="current-password"
              required
            />
            <button
              type="button"
              onClick={() => setVisible(!visible)}
              className="absolute inset-y-0 right-0 flex w-11 items-center justify-center text-encre-douce"
              aria-label={visible ? "Masquer le mot de passe" : "Afficher le mot de passe"}
            >
              {visible ? <EyeOff className="size-5" aria-hidden /> : <Eye className="size-5" aria-hidden />}
            </button>
          </div>
        </Champ>
        <button type="submit" className="bouton-primaire w-full" disabled={envoi}>
          {envoi ? "Connexion…" : "Se connecter"}
        </button>
      </form>
      <div className="mt-6 flex flex-col gap-2 text-center text-sm">
        <Link href="/mot-de-passe/oublie" className="lien">
          Mot de passe oublié ?
        </Link>
        <p className="text-encre-douce">
          Pas encore de compte ?{" "}
          <Link href="/inscription" className="lien">
            Créer mon compte
          </Link>
        </p>
      </div>
    </div>
  );
}
