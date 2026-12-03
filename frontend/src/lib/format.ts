// Dates affichées à l'heure de Dakar (UTC+0, sans heure d'été).
const FUSEAU = "Africa/Dakar";

export function date(iso: string | null | undefined): string {
  if (!iso) return "—";
  const jour = iso.length === 10 ? new Date(`${iso}T12:00:00Z`) : new Date(iso);
  return jour.toLocaleDateString("fr-FR", { day: "numeric", month: "long", year: "numeric", timeZone: FUSEAU });
}

export function dateHeure(iso: string | null | undefined): string {
  if (!iso) return "—";
  return new Date(iso).toLocaleString("fr-FR", {
    day: "numeric",
    month: "short",
    year: "numeric",
    hour: "2-digit",
    minute: "2-digit",
    timeZone: FUSEAU,
  });
}

/** « 771234567 » → « 77 123 45 67 » ; numéros avec indicatif laissés tels quels. */
export function telephone(numero: string | null | undefined): string {
  if (!numero) return "—";
  if (/^\d{9}$/.test(numero)) return numero.replace(/(\d{2})(\d{3})(\d{2})(\d{2})/, "$1 $2 $3 $4");
  if (/^\d{10}$/.test(numero)) return numero.replace(/(\d{2})(\d{2})(\d{2})(\d{2})(\d{2})/, "$1 $2 $3 $4 $5");
  return numero;
}

export function pluriel(nombre: number, singulier: string, plurielForme = `${singulier}s`): string {
  return `${nombre.toLocaleString("fr-FR")} ${nombre > 1 ? plurielForme : singulier}`;
}

/** 10000 → « 10 000 FCFA ». */
export function fcfa(montant: number | null | undefined): string {
  if (montant === null || montant === undefined) return "—";
  return `${montant.toLocaleString("fr-FR").replace(/ | /g, " ")} FCFA`;
}

/** « 2026-10 » → « octobre 2026 ». */
export function mois(anneeMois: string | null | undefined): string {
  if (!anneeMois) return "—";
  return new Date(`${anneeMois}-15T12:00:00Z`).toLocaleDateString("fr-FR", { month: "long", year: "numeric", timeZone: "UTC" });
}

/** « 2026-10 » + 10 mois → « d'octobre 2026 à juillet 2027 ». */
export function periode(premierMois: string | null, nombreMois: number | null): string {
  if (!premierMois || !nombreMois) return "";
  const [annee, m] = premierMois.split("-").map(Number);
  const fin = new Date(Date.UTC(annee, m - 1 + nombreMois - 1, 15));
  const debut = mois(premierMois);
  const finTexte = fin.toLocaleDateString("fr-FR", { month: "long", year: "numeric", timeZone: "UTC" });
  return `${/^[aeiouyh]/i.test(debut) ? "d'" : "de "}${debut} à ${finTexte}`;
}
