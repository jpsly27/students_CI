// Formes des réponses de l'API (voir backend : adapters/responses/Reponses.java).

export type StatutAdhesion = "EN_ATTENTE" | "ACTIF" | "REFUSE";
export type RoleBureau = "PRESIDENT" | "VICE_PRESIDENT" | "TRESORIER" | "TRESORIER_ADJOINT" | "SECRETARIAT" | "MEMBRE";
export type Permission =
  | "CONSULTER_ETUDIANTS"
  | "VALIDER_INSCRIPTIONS"
  | "MODIFIER_ETUDIANTS"
  | "GERER_BUREAU"
  | "CONSULTER_JOURNAL"
  | "CONSULTER_COTISATIONS"
  | "GERER_COTISATIONS"
  | "VALIDER_PAIEMENTS";

export interface CodeLibelle {
  code: string;
  libelle: string;
}

export interface Page<T> {
  elements: T[];
  total: number;
  page: number;
  taille: number;
}

export interface Fiche {
  compteId: string;
  matricule: string | null;
  statut: StatutAdhesion;
  statutLibelle: string;
  motifRefus: string | null;
  nom: string;
  prenoms: string;
  sexe: "F" | "M";
  dateNaissance: string;
  telephone: string;
  email: string;
  emailConfirme: boolean;
  compteActif: boolean;
  etablissementId: string | null;
  etablissementAutre: string | null;
  etablissement: string;
  filiere: string;
  niveau: string;
  niveauLibelle: string;
  ville: string;
  contactUrgenceNom: string | null;
  contactUrgenceTelephone: string | null;
  adhesionLe: string | null;
  creeLe: string;
  derniereConnexion: string | null;
  roleBureau: RoleBureau | null;
}

export interface Moi {
  compte: { id: string; nom: string; email: string; emailConfirme: boolean };
  etudiant: Fiche | null;
  bureau: { role: RoleBureau; libelle: string; permissions: Permission[] } | null;
}

export interface Connexion {
  etape: "CONNECTE" | "CODE_REQUIS";
  emailMasque: string | null;
  moi: Moi | null;
}

export interface Etablissement {
  id: string;
  nom: string;
  sigle: string | null;
  ville: string | null;
  libelle: string;
}

export interface ReferentielsPublics {
  association: { nom: string; sigle: string; validationBureau: boolean };
  etablissements: Etablissement[];
  niveaux: CodeLibelle[];
  sexes: CodeLibelle[];
}

export interface ReferentielsAdmin {
  roles: { code: RoleBureau; libelle: string; permissions: Permission[] }[];
  statuts: CodeLibelle[];
  actions: CodeLibelle[];
  moyens: CodeLibelle[];
  typesCotisation: CodeLibelle[];
  statutsSituation: CodeLibelle[];
  statutsPaiement: CodeLibelle[];
}

export interface ResumeEtudiant {
  compteId: string;
  matricule: string | null;
  nom: string;
  prenoms: string;
  email: string;
  telephone: string;
  etablissement: string;
  ville: string;
  niveauLibelle: string;
  statut: StatutAdhesion;
  statutLibelle: string;
  emailConfirme: boolean;
  compteActif: boolean;
  creeLe: string;
}

export interface Repartition {
  libelle: string;
  nombre: number;
}

export interface Synthese {
  membres: number;
  aValider: number;
  aConfirmer: number;
  refuses: number;
  nouveauxDuMois: number;
  parEtablissement: Repartition[];
  parVille: Repartition[];
}

export interface MembreBureau {
  compteId: string;
  nom: string;
  email: string;
  matricule: string | null;
  role: RoleBureau;
  roleLibelle: string;
  actif: boolean;
  derniereConnexion: string | null;
}

export interface EntreeJournal {
  id: string;
  date: string;
  acteur: string;
  action: string;
  actionLibelle: string;
  typeCible: string | null;
  idCible: string | null;
  libelleCible: string | null;
  avant: Record<string, unknown> | null;
  apres: Record<string, unknown> | null;
  ip: string | null;
}

// ----- Cotisations (phase 2)

export type StatutCotisation = "OUVERTE" | "CLOTUREE";
export type StatutSituation = "SOLDE" | "EN_ATTENTE" | "A_JOUR" | "EN_RETARD" | "PARTIEL" | "NON_PAYE";
export type StatutPaiement = "DECLARE" | "VALIDE" | "REJETE";
export type TypeMoyen = "WAVE" | "ORANGE_MONEY" | "FREE_MONEY" | "AUTRE";

export interface Moyen {
  type: TypeMoyen;
  typeLibelle: string;
  lien: string | null;
  numero: string | null;
  instructions: string | null;
}

export interface Cotisation {
  id: string;
  libelle: string;
  description: string | null;
  montant: number;
  echeance: string;
  type: "ANNUELLE" | "MENSUELLE" | "PONCTUELLE";
  typeLibelle: string;
  versementsMultiples: boolean;
  etablissementId: string | null;
  cible: string | null;
  moyens: Moyen[];
  statut: StatutCotisation;
  statutLibelle: string;
  creeLe: string;
  clotureeLe: string | null;
  /** Cotisation mensuelle seulement. */
  mensualite: number | null;
  /** « 2026-10 » */
  premierMois: string | null;
  nombreMois: number | null;
}

export interface Totaux {
  cibles: number;
  attendu: number;
  encaisse: number;
  resteAPercevoir: number;
  soldes: number;
  partiels: number;
  enAttente: number;
  nonPayes: number;
  paiementsEnAttente: number;
  montantEnAttente: number;
  tauxPaiement: number;
  aJour: number;
  enRetard: number;
  attenduADate: number;
  retardADate: number;
}

export interface FicheCotisation {
  cotisation: Cotisation;
  totaux: Totaux;
}

export interface Situation {
  compteId: string;
  matricule: string;
  nom: string;
  prenoms: string;
  etablissement: string;
  verse: number;
  enAttente: number;
  reste: number;
  statut: StatutSituation;
  statutLibelle: string;
  dernierVersement: string | null;
  /** Dû à ce jour non encore validé. */
  retard: number;
}

export interface PaiementCotisation {
  id: string;
  cotisationId: string;
  cotisationLibelle: string;
  cotisationMontant: number;
  etudiantId: string;
  etudiantNom: string | null;
  matricule: string | null;
  montant: number;
  moyen: TypeMoyen;
  moyenLibelle: string;
  numeroPayeur: string;
  reference: string;
  statut: StatutPaiement;
  statutLibelle: string;
  declareLe: string;
  traiteLe: string | null;
  traiteParNom: string | null;
  motifRejet: string | null;
  numeroRecu: string | null;
}

export interface MaCotisation {
  cotisation: Cotisation;
  verse: number;
  enAttente: number;
  reste: number;
  disponible: number;
  statut: StatutSituation;
  statutLibelle: string;
  paiements: PaiementCotisation[];
  /** Ce qui devait être payé à ce jour (mois commencés pour une mensuelle). */
  duADate: number;
  retard: number;
}
