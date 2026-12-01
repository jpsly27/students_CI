// Formes des réponses de l'API (voir backend : adapters/responses/Reponses.java).

export type StatutAdhesion = "EN_ATTENTE" | "ACTIF" | "REFUSE";
export type RoleBureau = "PRESIDENT" | "TRESORIER" | "SECRETARIAT" | "MEMBRE";
export type Permission =
  | "CONSULTER_ETUDIANTS"
  | "VALIDER_INSCRIPTIONS"
  | "MODIFIER_ETUDIANTS"
  | "GERER_BUREAU"
  | "CONSULTER_JOURNAL";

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
