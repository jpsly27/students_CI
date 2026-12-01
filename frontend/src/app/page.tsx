import { BadgeCheck, Mail, UserPlus } from "lucide-react";
import Link from "next/link";
import { Logo } from "@/components/Logo";
import { marque } from "@/config/marque";

const ETAPES = [
  { icone: UserPlus, titre: "Créez votre compte", texte: "Vos informations d'étudiant en 3 minutes, depuis votre téléphone." },
  { icone: Mail, titre: "Confirmez votre adresse", texte: "Ouvrez le lien reçu par e-mail." },
  {
    icone: BadgeCheck,
    titre: "Recevez votre matricule",
    texte: "Une fois votre adhésion validée par le bureau, il vous suit pour toutes les activités de l'association.",
  },
];

export default function Accueil() {
  return (
    <div className="min-h-dvh">
      <header className="mx-auto flex max-w-5xl items-center justify-between gap-4 px-4 py-4 sm:px-6">
        <Logo />
        <Link href="/connexion" className="bouton-secondaire min-h-10 px-3 text-sm">
          Se connecter
        </Link>
      </header>

      <main className="mx-auto max-w-5xl px-4 pb-16 sm:px-6">
        <section className="relative mt-4 overflow-hidden rounded-3xl bg-primaire px-6 py-12 text-white sm:px-12 sm:py-16">
          <div className="absolute inset-y-0 right-0 hidden w-4 sm:flex" aria-hidden>
            <span className="flex-1 bg-orange" />
            <span className="flex-1 bg-white" />
            <span className="flex-1 bg-[#3fb07a]" />
          </div>
          <p className="text-sm font-semibold text-white/80">{marque.association}</p>
          <h1 className="mt-3 max-w-2xl text-3xl font-extrabold leading-tight tracking-tight sm:text-5xl">
            Tous les étudiants ivoiriens du Sénégal, un seul portail.
          </h1>
          <p className="mt-4 max-w-xl text-[17px] text-white/85">
            Votre matricule de membre, vos cotisations et les annonces du bureau, au même endroit.
          </p>
          <div className="mt-8 flex flex-wrap gap-3">
            <Link href="/inscription" className="bouton-primaire bg-white text-primaire hover:bg-white/90">
              Créer mon compte
            </Link>
            <Link href="/connexion" className="bouton-secondaire border-white/40 bg-transparent text-white hover:bg-white/10">
              J&apos;ai déjà un compte
            </Link>
          </div>
        </section>

        <section className="mt-12" aria-labelledby="etapes">
          <h2 id="etapes" className="text-xl font-extrabold text-encre">
            Comment obtenir son matricule
          </h2>
          <ol className="mt-5 grid gap-4 sm:grid-cols-3">
            {ETAPES.map((e, i) => (
              <li key={e.titre} className="carte">
                <span className="inline-flex size-10 items-center justify-center rounded-full bg-orange-doux text-orange-encre">
                  <e.icone className="size-5" aria-hidden />
                </span>
                <p className="mt-4 text-[13px] font-bold text-encre-douce">Étape {i + 1}</p>
                <h3 className="mt-1 text-[17px] font-bold text-encre">{e.titre}</h3>
                <p className="mt-1.5 text-[15px] text-encre-douce">{e.texte}</p>
              </li>
            ))}
          </ol>
        </section>
      </main>

      <footer className="border-t border-ligne py-6 text-center text-[13px] text-encre-douce">
        {marque.association} ·{" "}
        <Link href="/confidentialite" className="lien">
          Confidentialité
        </Link>
      </footer>
    </div>
  );
}
