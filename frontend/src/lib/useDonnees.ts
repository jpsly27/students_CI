"use client";

import { useCallback, useEffect, useRef, useState } from "react";
import { api, ErreurApi, surNonConnecte } from "./api";

interface Etat<T> {
  chemin: string | null;
  donnees?: T;
  erreur?: ErreurApi;
}

// Dernière réponse connue de chaque lecture, le temps de l'onglet : une page déjà vue s'affiche aussitôt, puis se met
// à jour en arrière-plan (stale-while-revalidate). Vidé à la déconnexion et à toute réponse 401 (voir api.ts).
const cache = new Map<string, unknown>();

export function viderCacheDonnees() {
  cache.clear();
}

surNonConnecte(viderCacheDonnees);

function enCache<T>(chemin: string | null): Etat<T> {
  return chemin !== null && cache.has(chemin) ? { chemin, donnees: cache.get(chemin) as T } : { chemin: null };
}

/**
 * Charge une ressource GET de l'API. chemin = null : rien à charger.
 * La dernière réponse connue s'affiche tout de suite et la lecture repart en arrière-plan.
 * remplacer() met à jour la donnée locale après une écriture, sans recharger.
 */
export function useDonnees<T>(chemin: string | null) {
  const [etat, setEtat] = useState<Etat<T>>(() => enCache<T>(chemin));
  const [version, setVersion] = useState(0);
  // Changement de chemin : la réponse en cache (s'il y en a une) remplace aussitôt l'ancienne.
  if (chemin !== null && etat.chemin !== chemin && cache.has(chemin)) setEtat(enCache<T>(chemin));

  useEffect(() => {
    if (!chemin) return;
    let actif = true;
    api<T>(chemin).then(
      (donnees) => {
        cache.set(chemin, donnees);
        if (actif) setEtat({ chemin, donnees });
      },
      (erreur: ErreurApi) => {
        cache.delete(chemin);
        if (actif) setEtat({ chemin, erreur });
      },
    );
    return () => {
      actif = false;
    };
  }, [chemin, version]);

  const remplacer = useCallback(
    (donnees: T) => {
      if (chemin !== null) cache.set(chemin, donnees);
      setEtat({ chemin, donnees });
    },
    [chemin],
  );
  const recharger = useCallback(() => setVersion((v) => v + 1), []);
  const aJour = etat.chemin === chemin;

  return {
    donnees: aJour ? etat.donnees : undefined,
    erreur: aJour ? etat.erreur : undefined,
    chargement: chemin !== null && !aJour,
    remplacer,
    recharger,
  };
}

/**
 * Appelle action toutes les ms millisecondes tant que la page est visible, et aussitôt quand elle le redevient
 * (téléphone sorti de la poche, onglet repris). Sert au suivi des commandes, faute de temps réel.
 */
export function useIntervalle(action: () => void, ms: number) {
  const derniere = useRef(action);
  useEffect(() => {
    derniere.current = action;
  });
  useEffect(() => {
    const tic = () => {
      if (document.visibilityState === "visible") derniere.current();
    };
    const minuterie = setInterval(tic, ms);
    document.addEventListener("visibilitychange", tic);
    return () => {
      clearInterval(minuterie);
      document.removeEventListener("visibilitychange", tic);
    };
  }, [ms]);
}
