import type { Moi, Permission } from "./types";

/** Le rôle au bureau de la personne connectée permet-il cette action ? (le serveur vérifie aussi). */
export function peut(moi: Moi, permission: Permission): boolean {
  return moi.bureau?.permissions.includes(permission) ?? false;
}
