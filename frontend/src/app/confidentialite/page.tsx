import type { Metadata } from "next";
import { CadrePublic } from "@/components/CadrePublic";
import { marque } from "@/config/marque";

export const metadata: Metadata = { title: "Confidentialité" };

// Texte provisoire, à faire valider par le bureau avant la mise en ligne.
export default function Confidentialite() {
  return (
    <CadrePublic large>
      <article className="carte space-y-5 text-[15px] leading-relaxed text-encre">
        <h1 className="text-2xl font-extrabold">Politique de confidentialité</h1>
        <p className="text-encre-douce">
          {marque.association} gère ce portail pour tenir le fichier de ses membres. Voici ce que nous faisons de vos données.
        </p>
        <section>
          <h2 className="font-bold">Ce que nous collectons</h2>
          <p>
            Identité (nom, prénoms, sexe, date de naissance), coordonnées (e-mail, téléphone, ville), études (établissement,
            filière, niveau) et, si vous le donnez, un contact d&apos;urgence. Aucune pièce d&apos;identité ni numéro de passeport.
          </p>
        </section>
        <section>
          <h2 className="font-bold">Pourquoi</h2>
          <p>
            Gérer votre adhésion et votre matricule, suivre les cotisations, vous informer des activités de l&apos;association.
            Vos données ne sont ni vendues ni cédées.
          </p>
        </section>
        <section>
          <h2 className="font-bold">Qui y a accès</h2>
          <p>
            Les membres du bureau, selon leur rôle. Chacune de leurs actions sur les fiches est enregistrée dans un journal.
          </p>
        </section>
        <section>
          <h2 className="font-bold">Vos droits</h2>
          <p>
            Vous corrigez vous-même votre profil depuis votre espace. Pour corriger votre identité ou supprimer votre compte,
            écrivez au bureau. L&apos;historique de vos paiements est conservé pour la comptabilité de l&apos;association.
            Cadre : loi sénégalaise n° 2008-12 sur la protection des données à caractère personnel.
          </p>
        </section>
      </article>
    </CadrePublic>
  );
}
