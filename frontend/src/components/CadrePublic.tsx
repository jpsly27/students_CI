import Link from "next/link";
import type { ReactNode } from "react";
import { Logo } from "./Logo";

/** Cadre des pages sans session : en-tête simple et colonne centrée. */
export function CadrePublic({ children, large = false }: { children: ReactNode; large?: boolean }) {
  return (
    <div className="flex min-h-dvh flex-col">
      <header className="border-b border-ligne bg-surface">
        <div className="mx-auto flex max-w-5xl items-center justify-between gap-4 px-4 py-3 sm:px-6">
          <Link href="/" aria-label="Accueil">
            <Logo />
          </Link>
          <nav className="flex items-center gap-2 text-sm">
            <Link href="/connexion" className="bouton-secondaire min-h-10 px-3">
              Se connecter
            </Link>
          </nav>
        </div>
      </header>
      <main className={`mx-auto w-full flex-1 px-4 py-8 sm:px-6 sm:py-12 ${large ? "max-w-3xl" : "max-w-md"}`}>{children}</main>
      <footer className="border-t border-ligne py-6 text-center text-[13px] text-encre-douce">
        Association des étudiants ivoiriens au Sénégal
      </footer>
    </div>
  );
}
