import { Suspense } from "react";
import { Squelette } from "@/components/ui";
import { FilePaiements } from "./FilePaiements";

export default function PagePaiements() {
  return (
    <Suspense fallback={<Squelette lignes={5} />}>
      <FilePaiements />
    </Suspense>
  );
}
