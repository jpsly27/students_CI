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
