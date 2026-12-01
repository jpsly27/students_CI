import { Suspense } from "react";
import { Squelette } from "@/components/ui";
import { ListeEtudiants } from "./ListeEtudiants";

export default function PageEtudiants() {
  return (
    <Suspense fallback={<Squelette lignes={6} />}>
      <ListeEtudiants />
    </Suspense>
  );
}
