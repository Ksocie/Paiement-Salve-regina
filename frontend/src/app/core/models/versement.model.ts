export type Pupitre = 'SOPRANO' | 'ALTO' | 'TENOR' | 'BASSE' | 'MAESTRO' | 'BIENFAITEUR' | 'AUTRE';

export type MotifVersement = 'COTISATION' | 'CONCERT' | 'DON_LIBRE' | 'UNIFORME' | 'PROJET' | 'EVENEMENT' | 'ACTION_CARITATIVE' | 'ACTION_SOCIALE' | 'FONDS_SOUTIEN' | 'AUTRE' | string;

export type OperateurPaiement = 'WAVE' | 'ORANGE_MONEY' | 'MTN_MOMO' | 'MOOV_MONEY';

export type StatutVersement = 'EN_ATTENTE' | 'VALIDE' | 'ECHOUE' | 'ANNULE';

export type TypeCompteFonds = 'FONDS_SOUTIEN' | 'GENERAL';

export interface Decaissement {
  id?: number;
  reference?: string;
  typeFonds: TypeCompteFonds;
  typeFondsLibelle?: string;
  montant: number;
  motif: string;
  rubrique?: string;
  beneficiaire?: string;
  auteur?: string;
  dateCreation: string;
}

export interface CreerDecaissementDto {
  typeFonds: TypeCompteFonds;
  montant: number;
  motif: string;
  rubrique?: string;
  beneficiaire?: string;
  auteur?: string;
}

export interface BilanTresorerie {
  totalCollecteGeneral: number;
  totalFraisDepotGeneral?: number;
  totalDecaisseGeneral: number;
  totalFraisRetraitGeneral?: number;
  soldeGeneral: number;
  totalCollecteFondsSoutien: number;
  totalFraisDepotFondsSoutien?: number;
  totalDecaisseFondsSoutien: number;
  totalFraisRetraitFondsSoutien?: number;
  soldeFondsSoutien: number;
}

export interface CampagneMotif {
  id: number;
  code: string;
  typeMotif: MotifVersement;
  libelle: string;
  annee: number;
  actif: boolean;
  ordre: number;
}

export interface Versement {
  id: number;
  reference: string;
  nomDonateur: string;
  telephone: string;
  email?: string;
  pupitre: Pupitre;
  pupitreLibelle: string;
  rubrique?: string;
  rubriqueLibelle?: string;
  motif: MotifVersement;
  motifLibelle: string;
  annee: number;
  campagne?: string;
  montant: number;
  operateur: OperateurPaiement;
  operateurLibelle: string;
  statut: StatutVersement;
  statutLibelle: string;
  referencePasserelle?: string;
  urlPaiement?: string;
  dateCreation: string;
  dateValidation?: string;
  commentaire?: string;
}

export interface CreerVersementDto {
  nomDonateur: string;
  telephone: string;
  email?: string;
  pupitre: Pupitre;
  motif: MotifVersement;
  annee?: number;
  campagne?: string;
  montant: number;
  operateur: OperateurPaiement;
  commentaire?: string;
}

export interface Statistiques {
  totalCollecte: number;
  nombreTotalVersements: number;
  nombreVersementsValides: number;
  totalParPupitre: { [key: string]: number };
  totalParMotif: { [key: string]: number };
  totalParOperateur: { [key: string]: number };
  derniersVersements: Versement[];
}

export interface RubriqueOption {
  id?: number;
  typeRubrique: 'ACTION_SOCIALE' | 'ACTION_CARITATIVE' | 'EVENEMENT';
  titre: string;
  description?: string;
  actif?: boolean;
  dateCreation?: string;
}

export interface CreerRubriqueOptionDto {
  typeRubrique: 'ACTION_SOCIALE' | 'ACTION_CARITATIVE' | 'EVENEMENT';
  titre: string;
  description?: string;
}

export interface CompteTresorier {
  id: number;
  identifiant: string;
  nom: string;
  telephone?: string;
  role: 'ROLE_ADMIN' | 'ROLE_TRESORERIE';
  actif: boolean;
  dateCreation: string;
  dateDerniereConnexion?: string;
}

export interface CreerCompteDto {
  identifiant: string;
  nom: string;
  telephone?: string;
  motDePasse: string;
  role?: string;
}

export interface ReponseConnexionDto {
  succes: boolean;
  token?: string;
  nom?: string;
  identifiant?: string;
  role?: string;
  message?: string;
}
