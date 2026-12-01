"use client";

import { UserMinus, UserPlus } from "lucide-react";
import { useState, type FormEvent } from "react";
import { useSession } from "@/components/session";
import { Champ, EnTetePage, Message, Pastille, Squelette } from "@/components/ui";
import { api, ErreurApi } from "@/lib/api";
import { dateHeure } from "@/lib/format";
import { peut } from "@/lib/permissions";
import type { MembreBureau, ReferentielsAdmin, RoleBureau } from "@/lib/types";
import { useDonnees } from "@/lib/useDonnees";

const PERMISSIONS: Record<string, string> = {
  CONSULTER_ETUDIANTS: "voir les étudiants",
  VALIDER_INSCRIPTIONS: "valider les adhésions",
  MODIFIER_ETUDIANTS: "corriger et désactiver",
  GERER_BUREAU: "composer le bureau",
  CONSULTER_JOURNAL: "lire le journal",
};

export default function Bureau() {
  const { moi } = useSession();
  const gerer = peut(moi, "GERER_BUREAU");
  const { donnees: membres, erreur, recharger } = useDonnees<MembreBureau[]>("/admin/bureau");
  const { donnees: ref } = useDonnees<ReferentielsAdmin>("/admin/referentiels");
  const [identifiant, setIdentifiant] = useState("");
  const [role, setRole] = useState<RoleBureau>("MEMBRE");
  const [aRetirer, setARetirer] = useState<string | null>(null);
  const [erreurAction, setErreurAction] = useState<ErreurApi | null>(null);
  const [succes, setSucces] = useState<string | null>(null);

  async function agir(action: () => Promise<unknown>, message: string) {
    setErreurAction(null);
    setSucces(null);
    try {
      await action();
      setSucces(message);
      recharger();
      return true;
    } catch (err) {
      setErreurAction(err as ErreurApi);
      return false;
    }
  }

  async function ajouter(e: FormEvent) {
    e.preventDefault();
    const ok = await agir(
      () => api("/admin/bureau", "POST", { identifiant, role }),
      "Rôle attribué : il prendra effet à la prochaine connexion de la personne.",
    );
    if (ok) setIdentifiant("");
  }

  return (
    <>
      <EnTetePage
        titre="Bureau"
        sousTitre="Chaque rôle donne accès à certaines actions. Un rôle retiré prend effet immédiatement."
      />
      <div className="space-y-5">
        {succes && <Message type="succes">{succes}</Message>}
        {erreurAction && <Message type="erreur">{erreurAction.message}</Message>}
        {erreur && <Message type="erreur">{erreur.message}</Message>}

        {!membres ? (
          !erreur && <Squelette lignes={3} />
        ) : (
          <ul className="divide-y divide-ligne overflow-hidden rounded-2xl border border-ligne bg-surface">
            {membres.map((m) => {
              const estMoi = m.compteId === moi.compte.id;
              return (
                <li key={m.compteId} className="flex flex-wrap items-center gap-3 px-4 py-4 sm:px-5">
                  <div className="min-w-0 flex-1">
                    <p className="font-semibold text-encre">
                      {m.nom} {estMoi && <Pastille>Vous</Pastille>} {!m.actif && <Pastille teinte="rouge">Désactivé</Pastille>}
                    </p>
                    <p className="text-[13px] text-encre-douce">
                      {m.email}
                      {m.matricule && <> · <span className="font-mono">{m.matricule}</span></>} · dernière connexion :{" "}
                      {dateHeure(m.derniereConnexion)}
                    </p>
                  </div>
                  {gerer && !estMoi ? (
                    <div className="flex flex-wrap items-center gap-2">
                      <select
                        className="champ w-auto"
                        value={m.role}
                        aria-label={`Rôle de ${m.nom}`}
                        onChange={(e) =>
                          agir(() => api(`/admin/bureau/${m.compteId}`, "PUT", { role: e.target.value }), `Rôle de ${m.nom} modifié.`)
                        }
                      >
                        {ref?.roles.map((r) => (
                          <option key={r.code} value={r.code}>
                            {r.libelle}
                          </option>
                        ))}
                      </select>
                      {aRetirer === m.compteId ? (
                        <>
                          <button
                            type="button"
                            className="bouton-danger min-h-10"
                            onClick={async () => {
                              await agir(() => api(`/admin/bureau/${m.compteId}`, "DELETE"), `${m.nom} ne fait plus partie du bureau.`);
                              setARetirer(null);
                            }}
                          >
                            Confirmer
                          </button>
                          <button type="button" className="bouton-secondaire min-h-10" onClick={() => setARetirer(null)}>
                            Annuler
                          </button>
                        </>
                      ) : (
                        <button
                          type="button"
                          className="bouton-secondaire min-h-10"
                          onClick={() => setARetirer(m.compteId)}
                          aria-label={`Retirer ${m.nom} du bureau`}
                        >
                          <UserMinus className="size-4" aria-hidden /> Retirer
                        </button>
                      )}
                    </div>
                  ) : (
                    <Pastille teinte="vert">{m.roleLibelle}</Pastille>
                  )}
                </li>
              );
            })}
          </ul>
        )}

        {gerer && (
          <form onSubmit={ajouter} className="carte">
            <h2 className="text-lg font-bold text-encre">Ajouter au bureau</h2>
            <p className="mt-1 text-[15px] text-encre-douce">
              La personne doit avoir un compte avec une adresse e-mail confirmée : son code de connexion y sera envoyé.
            </p>
            <div className="mt-4 flex flex-wrap items-end gap-3">
              <Champ libelle="E-mail ou matricule" className="min-w-64 flex-1">
                <input className="champ" value={identifiant} onChange={(e) => setIdentifiant(e.target.value)} required />
              </Champ>
              <Champ libelle="Rôle">
                <select className="champ" value={role} onChange={(e) => setRole(e.target.value as RoleBureau)}>
                  {ref?.roles.map((r) => (
                    <option key={r.code} value={r.code}>
                      {r.libelle}
                    </option>
                  ))}
                </select>
              </Champ>
              <button type="submit" className="bouton-primaire">
                <UserPlus className="size-5" aria-hidden /> Ajouter
              </button>
            </div>
          </form>
        )}

        {ref && (
          <section className="carte">
            <h2 className="text-lg font-bold text-encre">Ce que permet chaque rôle</h2>
            <dl className="mt-4 grid gap-3 sm:grid-cols-2">
              {ref.roles.map((r) => (
                <div key={r.code}>
                  <dt className="font-semibold text-encre">{r.libelle}</dt>
                  <dd className="text-[15px] text-encre-douce">{r.permissions.map((p) => PERMISSIONS[p] ?? p).join(", ")}</dd>
                </div>
              ))}
            </dl>
          </section>
        )}
      </div>
    </>
  );
}
