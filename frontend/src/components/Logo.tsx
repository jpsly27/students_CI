import { marque } from "@/config/marque";

/** Emblème provisoire (bandes orange, blanc, vert) en attendant le logo de l'association. */
export function Embleme({ className = "size-9" }: { className?: string }) {
  return (
    <svg viewBox="0 0 36 36" className={className} aria-hidden>
      <rect width="36" height="36" rx="10" fill="#0b6b45" />
      <rect x="8" y="9" width="6" height="18" rx="1.5" fill="#e07800" />
      <rect x="15" y="9" width="6" height="18" rx="1.5" fill="#ffffff" />
      <rect x="22" y="9" width="6" height="18" rx="1.5" fill="#3fb07a" />
    </svg>
  );
}

export function Logo({ clair = false }: { clair?: boolean }) {
  return (
    <span className="inline-flex items-center gap-2.5">
      <Embleme />
      <span className="leading-tight">
        <span className={`block text-[15px] font-extrabold ${clair ? "text-white" : "text-encre"}`}>{marque.court}</span>
        <span className={`block text-xs font-medium ${clair ? "text-white/70" : "text-encre-douce"}`}>Portail des membres</span>
      </span>
    </span>
  );
}
