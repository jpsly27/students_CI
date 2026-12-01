// Client de l'API Spring, appelée en même origine (/api/* est relayé par next.config.ts).
// Session par cookie HttpOnly ; protection CSRF : le cookie XSRF-TOKEN est renvoyé dans l'en-tête X-XSRF-TOKEN.

export class ErreurApi extends Error {
  constructor(
    public readonly statut: number,
    public readonly code: string,
    message: string,
    public readonly details: Record<string, unknown> = {},
  ) {
    super(message);
  }

  /** Message d'erreur d'un champ (clé « nom », « telephone »...). */
  champ(nom: string): string | undefined {
    const valeur = this.details[nom];
    return typeof valeur === "string" ? valeur : undefined;
  }
}

const apres401 = new Set<() => void>();

/** Appelée à chaque réponse 401 (useDonnees y vide son cache). */
export function surNonConnecte(action: () => void) {
  apres401.add(action);
}

type Methode = "GET" | "POST" | "PUT" | "PATCH" | "DELETE";

function lireCookie(nom: string): string | undefined {
  return document.cookie
    .split("; ")
    .find((c) => c.startsWith(`${nom}=`))
    ?.slice(nom.length + 1);
}

async function jetonCsrf(): Promise<string> {
  let jeton = lireCookie("XSRF-TOKEN");
  if (!jeton) {
    await fetch("/api/v1/auth/csrf", { credentials: "same-origin" });
    jeton = lireCookie("XSRF-TOKEN");
  }
  return decodeURIComponent(jeton ?? "");
}

export async function api<T>(chemin: string, methode: Methode = "GET", corps?: unknown): Promise<T> {
  return executer<T>(chemin, methode, corps, true);
}

async function executer<T>(chemin: string, methode: Methode, corps: unknown, reessayer: boolean): Promise<T> {
  const enTetes: Record<string, string> = { Accept: "application/json" };
  if (corps !== undefined) enTetes["Content-Type"] = "application/json";
  if (methode !== "GET") enTetes["X-XSRF-TOKEN"] = await jetonCsrf();

  let reponse: Response;
  try {
    reponse = await fetch(`/api/v1${chemin}`, {
      method: methode,
      headers: enTetes,
      body: corps === undefined ? undefined : JSON.stringify(corps),
      credentials: "same-origin",
    });
  } catch {
    throw new ErreurApi(0, "RESEAU", "Connexion impossible. Vérifiez votre réseau puis réessayez.");
  }

  const texte = await reponse.text();
  let donnees: unknown = undefined;
  try {
    donnees = texte ? JSON.parse(texte) : undefined;
  } catch {
    // Réponse non JSON (serveur indisponible derrière le relais)
  }

  if (!reponse.ok) {
    // Session terminée : rien de ce qui a été lu avec elle ne doit rester affiché.
    if (reponse.status === 401) apres401.forEach((f) => f());
    const erreur = (donnees ?? {}) as { code?: string; message?: string; details?: Record<string, unknown> };
    if (reponse.status === 403 && erreur.code === "JETON_CSRF_INVALIDE" && reessayer) {
      document.cookie = "XSRF-TOKEN=; Max-Age=0; path=/";
      return executer<T>(chemin, methode, corps, false);
    }
    throw new ErreurApi(
      reponse.status,
      erreur.code ?? "ERREUR",
      erreur.message ??
        (reponse.status >= 500
          ? "Le service ne répond pas pour le moment. Réessayez dans un instant."
          : "Une erreur est survenue."),
      erreur.details ?? {},
    );
  }
  return donnees as T;
}
