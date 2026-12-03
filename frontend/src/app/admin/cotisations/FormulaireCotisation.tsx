"use client";

import { Plus, Trash2 } from "lucide-react";
import { useRouter } from "next/navigation";
import { useState, type FormEvent } from "react";
import { Champ, Message, Squelette } from "@/components/ui";
import { api, ErreurApi } from "@/lib/api";
import { fcfa, periode } from "@/lib/format";
import type { Cotisation, FicheCotisation, ReferentielsAdmin, ReferentielsPublics, TypeMoyen } from "@/lib/types";
import { useDonnees } from "@/lib/useDonnees";

interface LigneMoyen {
  type: TypeMoyen;
  lien: string;
  numero: string;
  instructions: string;
}

const MOYENS_MAX = 4;

/** Création (cotisation absente) ou modification d'une cotisation. */
export function FormulaireCotisation({ cotisation, engagee = false }: { cotisation?: Cotisation; engagee?: boolean }) {
  const router = useRouter();
  const { donnees: refAdmin } = useDonnees<ReferentielsAdmin>("/admin/referentiels");
  const { donnees: refPublic } = useDonnees<ReferentielsPublics>("/public/referentiels");
  const [v, setV] = useState({
    libelle: cotisation?.libelle ?? "",
    description: cotisation?.description ?? "",
    montant: cotisation ? String(cotisation.montant) : "",
    echeance: cotisation?.echeance ?? "",
    type: cotisation?.type ?? "MENSUELLE",
    versementsMultiples: cotisation?.versementsMultiples ?? false,
    etablissementId: cotisation?.etablissementId ?? "",
    mensualite: cotisation?.mensualite ? String(cotisation.mensualite) : "",
    premierMois: cotisation?.premierMois ?? "",
    nombreMois: String(cotisation?.nombreMois ?? 10),
  });
  const [moyens, setMoyens] = useState<LigneMoyen[]>(
    cotisation?.moyens.map((m) => ({ type: m.type, lien: m.lien ?? "", numero: m.numero ?? "", instructions: m.instructions ?? "" })) ?? [
      { type: "WAVE", lien: "", numero: "", instructions: "" },
    ],
  );
  const [erreur, setErreur] = useState<ErreurApi | null>(null);
  const [envoi, setEnvoi] = useState(false);

  if (!refAdmin || !refPublic) return <Squelette lignes={6} />;
  const e = (champ: string) => erreur?.champ(champ);
  const mensuelle = v.type === "MENSUELLE";
  const totalMensuel = (Number(v.mensualite) || 0) * (Number(v.nombreMois) || 0);

  function changerMoyen(i: number, champ: keyof LigneMoyen, valeur: string) {
    setMoyens(moyens.map((m, j) => (j === i ? { ...m, [champ]: valeur } : m)));
  }

  async function enregistrer(ev: FormEvent) {
    ev.preventDefault();
    setEnvoi(true);
    setErreur(null);
    const corps = {
      ...v,
      montant: !mensuelle && v.montant ? Number(v.montant) : null,
      echeance: (!mensuelle && v.echeance) || null,
      etablissementId: v.etablissementId || null,
      mensualite: mensuelle && v.mensualite ? Number(v.mensualite) : null,
      premierMois: (mensuelle && v.premierMois) || null,
      nombreMois: mensuelle ? Number(v.nombreMois) : null,
      moyens: moyens.map((m) => ({
        type: m.type,
        lien: m.lien || null,
        numero: m.numero || null,
        instructions: m.instructions || null,
      })),
    };
    try {
      const fiche = cotisation
        ? await api<FicheCotisation>(`/admin/cotisations/${cotisation.id}`, "PUT", corps)
        : await api<FicheCotisation>("/admin/cotisations", "POST", corps);
      router.replace(`/admin/cotisations/${fiche.cotisation.id}`);
    } catch (err) {
      setErreur(err as ErreurApi);
      window.scrollTo({ top: 0, behavior: "smooth" });
    } finally {
      setEnvoi(false);
    }
  }

  return (
    <form onSubmit={enregistrer} className="space-y-5" noValidate>
      {erreur && <Message type="erreur">{erreur.message}</Message>}
      {engagee && (
        <Message type="attente">
          Des paiements ont déjà été déclarés : le montant, les mois, la cible, le type et les versements multiples ne peuvent plus changer.
        </Message>
      )}

      <section className="carte grid gap-4 sm:grid-cols-2">
        <Champ libelle="Libellé" erreur={e("libelle")} className="sm:col-span-2">
          <input
            className="champ"
            value={v.libelle}
            onChange={(ev) => setV({ ...v, libelle: ev.target.value })}
            placeholder="Cotisations mensuelles 2026-2027"
            aria-invalid={!!e("libelle")}
          />
        </Champ>
        <Champ libelle="Description" erreur={e("description")} facultatif className="sm:col-span-2">
          <textarea
            className="champ min-h-24"
            value={v.description}
            onChange={(ev) => setV({ ...v, description: ev.target.value })}
            placeholder="À quoi sert cette cotisation (votée en assemblée générale…)"
          />
        </Champ>
        <Champ libelle="Type" erreur={e("type")}>
          <select
            className="champ"
            value={v.type}
            disabled={engagee}
            onChange={(ev) => setV({ ...v, type: ev.target.value as Cotisation["type"] })}
          >
            {refAdmin.typesCotisation.map((t) => (
              <option key={t.code} value={t.code}>
                {t.libelle}
              </option>
            ))}
          </select>
        </Champ>
        <Champ libelle="Membres concernés" erreur={e("etablissementId")}>
          <select
            className="champ"
            value={v.etablissementId}
            disabled={engagee}
            onChange={(ev) => setV({ ...v, etablissementId: ev.target.value })}
          >
            <option value="">Tous les membres</option>
            {refPublic.etablissements.map((et) => (
              <option key={et.id} value={et.id}>
                Membres de {et.sigle ?? et.nom}
              </option>
            ))}
          </select>
        </Champ>
        {mensuelle ? (
          <>
            <Champ libelle="Mensualité (FCFA)" erreur={e("mensualite")}>
              <input
                className="champ"
                inputMode="numeric"
                value={v.mensualite}
                disabled={engagee}
                onChange={(ev) => setV({ ...v, mensualite: ev.target.value.replace(/\D/g, "") })}
                aria-invalid={!!e("mensualite")}
              />
            </Champ>
            <div className="grid grid-cols-2 gap-4">
              <Champ libelle="Premier mois" erreur={e("premierMois")}>
                <input
                  className="champ"
                  type="month"
                  value={v.premierMois}
                  disabled={engagee}
                  onChange={(ev) => setV({ ...v, premierMois: ev.target.value })}
                  aria-invalid={!!e("premierMois")}
                />
              </Champ>
              <Champ libelle="Nombre de mois" erreur={e("nombreMois")}>
                <select
                  className="champ"
                  value={v.nombreMois}
                  disabled={engagee}
                  onChange={(ev) => setV({ ...v, nombreMois: ev.target.value })}
                >
                  {Array.from({ length: 12 }, (_, i) => (
                    <option key={i + 1} value={String(i + 1)}>
                      {i + 1}
                    </option>
                  ))}
                </select>
              </Champ>
            </div>
            <p className="rounded-xl bg-surface-douce px-4 py-3 text-sm text-encre sm:col-span-2">
              {totalMensuel > 0 && v.premierMois ? (
                <>
                  {v.nombreMois} mois × {fcfa(Number(v.mensualite))} = <strong>{fcfa(totalMensuel)}</strong> par membre,{" "}
                  {periode(v.premierMois, Number(v.nombreMois))}. Chaque membre paie un ou plusieurs mois à la fois ; il est
                  « en retard » dès qu&apos;un mois commencé n&apos;est pas payé.
                </>
              ) : (
                "Indiquez la mensualité et le premier mois : le total et la période s'affichent ici."
              )}
            </p>
          </>
        ) : (
          <>
            <Champ libelle="Montant par membre (FCFA)" erreur={e("montant")}>
              <input
                className="champ"
                inputMode="numeric"
                value={v.montant}
                disabled={engagee}
                onChange={(ev) => setV({ ...v, montant: ev.target.value.replace(/\D/g, "") })}
                aria-invalid={!!e("montant")}
              />
            </Champ>
            <Champ libelle="Échéance" erreur={e("echeance")}>
              <input
                className="champ"
                type="date"
                value={v.echeance}
                onChange={(ev) => setV({ ...v, echeance: ev.target.value })}
                aria-invalid={!!e("echeance")}
              />
            </Champ>
            <label className="flex items-start gap-3 text-[15px] sm:col-span-2">
              <input
                type="checkbox"
                className="mt-1 size-5 shrink-0 accent-[var(--primaire)]"
                checked={v.versementsMultiples}
                disabled={engagee}
                onChange={(ev) => setV({ ...v, versementsMultiples: ev.target.checked })}
              />
              <span>
                <strong>Paiement en plusieurs tranches</strong>
                <span className="block text-[13px] text-encre-douce">
                  Pour les grands événements. Sinon, chaque membre paie le montant complet en une fois.
                </span>
              </span>
            </label>
          </>
        )}
      </section>

      <section className="carte space-y-4">
        <div>
          <h2 className="text-lg font-bold text-encre">Moyens de paiement</h2>
          <p className="mt-1 text-[15px] text-encre-douce">
            Un lien de paiement (Wave Business) que le portail ouvre, ou un numéro / code marchand avec les instructions. Les
            comptes doivent être au nom de l&apos;association.
          </p>
          {e("moyens") && <p className="mt-2 text-[13px] font-semibold text-rouge">{e("moyens")}</p>}
        </div>
        {moyens.map((m, i) => (
          <fieldset key={i} className="grid gap-3 rounded-xl border border-ligne p-4 sm:grid-cols-[180px_1fr_1fr]">
            <legend className="sr-only">Moyen {i + 1}</legend>
            <Champ libelle="Opérateur" erreur={e(`moyens.${i}.type`)}>
              <select className="champ" value={m.type} onChange={(ev) => changerMoyen(i, "type", ev.target.value)}>
                {refAdmin.moyens.map((x) => (
                  <option key={x.code} value={x.code}>
                    {x.libelle}
                  </option>
                ))}
              </select>
            </Champ>
            <Champ libelle="Lien de paiement" erreur={e(`moyens.${i}.lien`)} facultatif>
              <input
                className="champ"
                type="url"
                value={m.lien}
                onChange={(ev) => changerMoyen(i, "lien", ev.target.value)}
                placeholder="https://…"
                aria-invalid={!!e(`moyens.${i}.lien`)}
              />
            </Champ>
            <Champ libelle="Numéro ou code marchand" erreur={e(`moyens.${i}.numero`)} facultatif>
              <input
                className="champ"
                value={m.numero}
                onChange={(ev) => changerMoyen(i, "numero", ev.target.value)}
                aria-invalid={!!e(`moyens.${i}.numero`)}
              />
            </Champ>
            <Champ libelle="Instructions" erreur={e(`moyens.${i}.instructions`)} facultatif className="sm:col-span-2">
              <input
                className="champ"
                value={m.instructions}
                onChange={(ev) => changerMoyen(i, "instructions", ev.target.value)}
                placeholder="Ex. : composez le code, saisissez le montant, validez avec votre code secret"
              />
            </Champ>
            <div className="flex items-end">
              <button
                type="button"
                className="bouton-secondaire min-h-11 w-full"
                disabled={moyens.length === 1}
                onClick={() => setMoyens(moyens.filter((_, j) => j !== i))}
              >
                <Trash2 className="size-4" aria-hidden /> Retirer
              </button>
            </div>
          </fieldset>
        ))}
        {moyens.length < MOYENS_MAX && (
          <button
            type="button"
            className="bouton-secondaire"
            onClick={() => setMoyens([...moyens, { type: "ORANGE_MONEY", lien: "", numero: "", instructions: "" }])}
          >
            <Plus className="size-4" aria-hidden /> Ajouter un moyen
          </button>
        )}
      </section>

      <button type="submit" className="bouton-primaire" disabled={envoi}>
        {envoi ? "Enregistrement…" : cotisation ? "Enregistrer les modifications" : "Créer la cotisation"}
      </button>
    </form>
  );
}
