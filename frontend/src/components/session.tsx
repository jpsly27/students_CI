"use client";

import { useRouter } from "next/navigation";
import { createContext, useContext, useEffect, type ReactNode } from "react";
import { api } from "@/lib/api";
import type { Moi } from "@/lib/types";
import { useDonnees, viderCacheDonnees } from "@/lib/useDonnees";
import { Message, Squelette } from "./ui";

interface Session {
  moi: Moi;
  recharger: () => void;
  deconnecter: () => Promise<void>;
}

const ContexteSession = createContext<Session | null>(null);

export function useSession(): Session {
  const session = useContext(ContexteSession);
  if (!session) throw new Error("useSession() hors d'un espace connecté");
  return session;
}

/**
 * Garde d'un espace connecté : charge /auth/me, renvoie vers la connexion sans session ou si accepter(moi) refuse
 * (redirection fournie par l'appelant), puis rend l'espace avec la session en contexte.
 */
export function GardeSession({
  accepter,
  children,
}: {
  accepter: (moi: Moi) => string | null;
  children: (session: Session) => ReactNode;
}) {
  const router = useRouter();
  const { donnees: moi, erreur, recharger } = useDonnees<Moi>("/auth/me");
  const nonConnecte = erreur && (erreur.statut === 401 || erreur.statut === 403);
  const redirection = moi ? accepter(moi) : null;

  useEffect(() => {
    if (nonConnecte) router.replace(`/connexion?suite=${encodeURIComponent(window.location.pathname)}`);
    else if (redirection) router.replace(redirection);
  }, [nonConnecte, redirection, router]);

  if (!moi || redirection) {
    return (
      <div className="mx-auto max-w-3xl p-6">
        {erreur && !nonConnecte ? <Message type="erreur">{erreur.message}</Message> : <Squelette lignes={4} />}
      </div>
    );
  }

  async function deconnecter() {
    await api("/auth/logout", "POST").catch(() => undefined);
    viderCacheDonnees();
    router.replace("/connexion");
  }

  const session = { moi, recharger, deconnecter };
  return <ContexteSession.Provider value={session}>{children(session)}</ContexteSession.Provider>;
}
