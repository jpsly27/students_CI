"use client";

import { LogOut, type LucideIcon } from "lucide-react";
import Link from "next/link";
import { usePathname } from "next/navigation";
import type { ReactNode } from "react";
import { Logo } from "./Logo";

export interface EntreeNavigation {
  href: string;
  libelle: string;
  icone: LucideIcon;
  exact?: boolean;
}

/**
 * Cadre des espaces connectés : barre latérale à partir de 1024 px, barre d'onglets en bas sur téléphone.
 * autreEspace : lien vers l'espace étudiant depuis le bureau, et inversement.
 */
export function Espace({
  navigation,
  sousTitre,
  nom,
  autreEspace,
  onDeconnexion,
  children,
}: {
  navigation: EntreeNavigation[];
  sousTitre: string;
  nom: string;
  autreEspace?: { href: string; libelle: string };
  onDeconnexion: () => void;
  children: ReactNode;
}) {
  const chemin = usePathname();
  const actif = (e: EntreeNavigation) => (e.exact ? chemin === e.href : chemin === e.href || chemin.startsWith(`${e.href}/`));

  return (
    <div className="min-h-dvh lg:flex">
      <aside className="hidden w-64 shrink-0 flex-col border-r border-ligne bg-surface lg:flex">
        <div className="border-b border-ligne px-5 py-4">
          <Logo />
          <p className="mt-3 inline-flex rounded-full bg-orange-doux px-2.5 py-0.5 text-xs font-bold text-orange-encre">
            {sousTitre}
          </p>
        </div>
        <nav className="flex-1 space-y-1 p-3" aria-label="Navigation principale">
          {navigation.map((e) => (
            <Link
              key={e.href}
              href={e.href}
              aria-current={actif(e) ? "page" : undefined}
              className={`flex min-h-11 items-center gap-3 rounded-lg px-3 text-[15px] font-semibold ${
                actif(e) ? "bg-primaire-doux text-primaire" : "text-encre-douce hover:bg-surface-douce hover:text-encre"
              }`}
            >
              <e.icone className="size-5" aria-hidden />
              {e.libelle}
            </Link>
          ))}
        </nav>
        <div className="space-y-2 border-t border-ligne p-4">
          <p className="truncate text-sm font-semibold text-encre" title={nom}>
            {nom}
          </p>
          {autreEspace && (
            <Link href={autreEspace.href} className="lien block text-sm">
              {autreEspace.libelle}
            </Link>
          )}
          <button type="button" onClick={onDeconnexion} className="bouton-secondaire min-h-10 w-full text-sm">
            <LogOut className="size-4" aria-hidden />
            Se déconnecter
          </button>
        </div>
      </aside>

      <header className="sticky top-0 z-10 flex items-center justify-between gap-3 border-b border-ligne bg-surface/95 px-4 py-3 backdrop-blur lg:hidden">
        <Logo />
        <div className="flex items-center gap-1">
          {autreEspace && (
            <Link href={autreEspace.href} className="rounded-lg px-2 py-2 text-[13px] font-semibold text-primaire">
              {autreEspace.libelle}
            </Link>
          )}
          <button type="button" onClick={onDeconnexion} className="rounded-lg p-2.5 text-encre-douce" aria-label="Se déconnecter">
            <LogOut className="size-5" aria-hidden />
          </button>
        </div>
      </header>

      <main className="min-w-0 flex-1 px-4 pb-28 pt-6 sm:px-6 lg:px-10 lg:pb-12 lg:pt-10">
        <div className="mx-auto max-w-5xl">{children}</div>
      </main>

      {/* Au-delà de 5 entrées, la barre défile horizontalement plutôt que d'écraser les libellés. */}
      <nav
        aria-label="Navigation principale"
        className="fixed inset-x-0 bottom-0 z-10 flex overflow-x-auto border-t border-ligne bg-surface pb-[env(safe-area-inset-bottom)] lg:hidden"
      >
        {navigation.map((e) => (
          <Link
            key={e.href}
            href={e.href}
            aria-current={actif(e) ? "page" : undefined}
            className={`flex min-h-14 min-w-[72px] flex-1 shrink-0 flex-col items-center justify-center gap-0.5 whitespace-nowrap px-1 text-[11px] font-semibold ${
              actif(e) ? "text-primaire" : "text-encre-douce"
            }`}
          >
            <e.icone className="size-5" aria-hidden />
            {e.libelle}
          </Link>
        ))}
      </nav>
    </div>
  );
}
