import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpHeaders, HttpParams } from '@angular/common/http';
import { Observable, catchError, of, tap } from 'rxjs';
import {
  BilanTresorerie,
  CompteTresorier,
  CreerCompteDto,
  CreerDecaissementDto,
  CreerRubriqueOptionDto,
  CreerVersementDto,
  Decaissement,
  ReponseConnexionDto,
  RubriqueOption,
  Statistiques,
  Versement
} from '../models/versement.model';

@Injectable({
  providedIn: 'root'
})
export class VersementService {
  private readonly http = inject(HttpClient);
  private readonly apiBase = (typeof window !== 'undefined' && window.location.port === '4200')
    ? 'http://localhost:8082/api'
    : '/api';
  private readonly apiUrl = `${this.apiBase}/versements`;
  private readonly optionsUrl = `${this.apiBase}/rubriques-options`;
  private readonly authUrl = `${this.apiBase}/auth`;
  private readonly adminUrl = `${this.apiBase}/admin/comptes`;

  private readonly CLE_TOKEN_SESSION = 'salve_regina_tresorerie_token';
  private readonly CLE_NOM_SESSION = 'salve_regina_tresorerie_nom';
  private readonly CLE_IDENTIFIANT_SESSION = 'salve_regina_tresorerie_id';
  private readonly CLE_ROLE_SESSION = 'salve_regina_tresorerie_role';

  private tokenEnMemoire: string | null = null;
  private nomEnMemoire: string | null = null;
  private identifiantEnMemoire: string | null = null;
  private roleEnMemoire: string | null = null;

  constructor() {
    if (typeof window !== 'undefined') {
      try {
        const savedToken = sessionStorage.getItem(this.CLE_TOKEN_SESSION) || localStorage.getItem(this.CLE_TOKEN_SESSION);
        const savedNom = sessionStorage.getItem(this.CLE_NOM_SESSION) || localStorage.getItem(this.CLE_NOM_SESSION);
        const savedId = sessionStorage.getItem(this.CLE_IDENTIFIANT_SESSION) || localStorage.getItem(this.CLE_IDENTIFIANT_SESSION);
        const savedRole = sessionStorage.getItem(this.CLE_ROLE_SESSION) || localStorage.getItem(this.CLE_ROLE_SESSION);
        if (savedToken) {
          this.tokenEnMemoire = savedToken;
          this.nomEnMemoire = savedNom;
          this.identifiantEnMemoire = savedId;
          this.roleEnMemoire = savedRole;
        }
      } catch {}
    }
  }

  // =========================================================================
  // GESTION DE LA SESSION & AUTHENTIFICATION
  // =========================================================================

  seConnecter(identifiant: string, motDePasse: string): Observable<ReponseConnexionDto> {
    return this.http.post<ReponseConnexionDto>(`${this.authUrl}/connexion`, { identifiant, motDePasse }).pipe(
      tap(res => {
        if (res.succes && res.token) {
          this.enregistrerSession(res);
        }
      })
    );
  }

  enregistrerSession(res: ReponseConnexionDto): void {
    if (!res.token) return;
    this.tokenEnMemoire = res.token.trim();
    this.nomEnMemoire = res.nom ? res.nom.trim() : 'Trésorerie';
    this.identifiantEnMemoire = res.identifiant ? res.identifiant.trim() : '';
    this.roleEnMemoire = res.role ? res.role.trim() : 'ROLE_TRESORERIE';

    if (typeof window !== 'undefined') {
      try {
        sessionStorage.setItem(this.CLE_TOKEN_SESSION, this.tokenEnMemoire);
        localStorage.setItem(this.CLE_TOKEN_SESSION, this.tokenEnMemoire);
        sessionStorage.setItem(this.CLE_NOM_SESSION, this.nomEnMemoire);
        localStorage.setItem(this.CLE_NOM_SESSION, this.nomEnMemoire);
        sessionStorage.setItem(this.CLE_IDENTIFIANT_SESSION, this.identifiantEnMemoire);
        localStorage.setItem(this.CLE_IDENTIFIANT_SESSION, this.identifiantEnMemoire);
        sessionStorage.setItem(this.CLE_ROLE_SESSION, this.roleEnMemoire);
        localStorage.setItem(this.CLE_ROLE_SESSION, this.roleEnMemoire);
      } catch {}
    }
  }

  deconnecter(): void {
    const token = this.tokenEnMemoire;
    this.tokenEnMemoire = null;
    this.nomEnMemoire = null;
    this.identifiantEnMemoire = null;
    this.roleEnMemoire = null;

    if (typeof window !== 'undefined') {
      try {
        sessionStorage.removeItem(this.CLE_TOKEN_SESSION);
        sessionStorage.removeItem(this.CLE_NOM_SESSION);
        sessionStorage.removeItem(this.CLE_IDENTIFIANT_SESSION);
        sessionStorage.removeItem(this.CLE_ROLE_SESSION);
        localStorage.removeItem(this.CLE_TOKEN_SESSION);
        localStorage.removeItem(this.CLE_NOM_SESSION);
        localStorage.removeItem(this.CLE_IDENTIFIANT_SESSION);
        localStorage.removeItem(this.CLE_ROLE_SESSION);
      } catch {}
    }

    if (token) {
      this.http.post(`${this.authUrl}/deconnexion`, {}, {
        headers: new HttpHeaders({ 'X-Tresorerie-Token': token })
      }).subscribe({ error: () => {} });
    }
  }

  deconnecterTresorerie(): void {
    this.deconnecter();
  }

  obtenirToken(): string | null {
    return this.tokenEnMemoire;
  }

  obtenirNomConnecte(): string {
    return this.nomEnMemoire || 'Trésorerie';
  }

  obtenirIdentifiantConnecte(): string {
    return this.identifiantEnMemoire || '';
  }

  obtenirRoleConnecte(): string {
    return this.roleEnMemoire || '';
  }

  estConnecte(): boolean {
    return !!this.tokenEnMemoire;
  }

  estTresorierConnecte(): boolean {
    return this.estConnecte();
  }

  estAdmin(): boolean {
    return this.estConnecte() && (this.roleEnMemoire || '').trim().toUpperCase() === 'ROLE_ADMIN';
  }

  public getAuthHeaders(): HttpHeaders {
    const token = this.obtenirToken() || '';
    return new HttpHeaders({
      'Authorization': `Bearer ${token}`,
      'X-Tresorerie-Token': token,
      'Content-Type': 'application/json'
    });
  }

  verifierSession(): Observable<{ actif?: boolean; connecte?: boolean; identifiant?: string; nom?: string; role?: string }> {
    const token = this.tokenEnMemoire;
    if (!token) {
      return of({ actif: false, connecte: false });
    }
    return this.http.get<{ actif?: boolean; connecte?: boolean; identifiant?: string; nom?: string; role?: string }>(
      `${this.authUrl}/session`,
      { headers: this.getAuthHeaders() }
    ).pipe(
      tap(res => {
        const estValide = res && (res.actif === true || res.connecte === true);
        if (estValide) {
          if (res.role) {
            this.roleEnMemoire = res.role.trim();
            try {
              sessionStorage.setItem(this.CLE_ROLE_SESSION, this.roleEnMemoire);
              localStorage.setItem(this.CLE_ROLE_SESSION, this.roleEnMemoire);
            } catch {}
          }
          if (res.nom) {
            this.nomEnMemoire = res.nom.trim();
            try {
              sessionStorage.setItem(this.CLE_NOM_SESSION, this.nomEnMemoire);
              localStorage.setItem(this.CLE_NOM_SESSION, this.nomEnMemoire);
            } catch {}
          }
          if (res.identifiant) {
            this.identifiantEnMemoire = res.identifiant.trim();
            try {
              sessionStorage.setItem(this.CLE_IDENTIFIANT_SESSION, this.identifiantEnMemoire);
              localStorage.setItem(this.CLE_IDENTIFIANT_SESSION, this.identifiantEnMemoire);
            } catch {}
          }
        }
      }),
      catchError((err) => {
        // Déconnexion uniquement si le serveur répond explicitement 401 Unauthorized
        if (err?.status === 401) {
          this.deconnecter();
          return of({ actif: false, connecte: false });
        }
        // En cas de glitch réseau passager, conserver la session locale
        return of({ actif: true, connecte: true, role: this.roleEnMemoire || 'ROLE_TRESORERIE', nom: this.nomEnMemoire || 'Trésorerie' });
      })
    );
  }

  // =========================================================================
  // GESTION DES COMPTES TRÉSORIÈRES (RÉSERVÉ À L'ADMINISTRATEUR)
  // =========================================================================

  listerComptesAdmin(): Observable<CompteTresorier[]> {
    return this.http.get<CompteTresorier[]>(this.adminUrl, { headers: this.getAuthHeaders() });
  }

  creerCompteAdmin(dto: CreerCompteDto): Observable<CompteTresorier> {
    return this.http.post<CompteTresorier>(this.adminUrl, dto, { headers: this.getAuthHeaders() });
  }

  toggleStatutCompteAdmin(id: number): Observable<CompteTresorier> {
    return this.http.patch<CompteTresorier>(`${this.adminUrl}/${id}/toggle`, {}, { headers: this.getAuthHeaders() });
  }

  reinitialiserMdpAdmin(id: number, nouveauMotDePasse: string): Observable<{ succes: boolean; message: string }> {
    return this.http.post<{ succes: boolean; message: string }>(
      `${this.adminUrl}/${id}/reinitialiser-mdp`,
      { nouveauMotDePasse },
      { headers: this.getAuthHeaders() }
    );
  }

  supprimerCompteAdmin(id: number): Observable<{ succes: boolean; message: string }> {
    return this.http.delete<{ succes: boolean; message: string }>(`${this.adminUrl}/${id}`, { headers: this.getAuthHeaders() });
  }

  // =========================================================================
  // EXPORTATION EXCEL (.XLSX)
  // =========================================================================

  telechargerExportGlobal(): Observable<Blob> {
    const token = this.obtenirToken() || '';
    const headers = new HttpHeaders({ 'X-Tresorerie-Token': token });
    return this.http.get(`${this.apiUrl}/tresorerie/export-excel`, {
      headers,
      responseType: 'blob'
    });
  }

  telechargerExportFonds(): Observable<Blob> {
    const token = this.obtenirToken() || '';
    const headers = new HttpHeaders({ 'X-Tresorerie-Token': token });
    return this.http.get(`${this.apiUrl}/tresorerie/export-fonds-excel`, {
      headers,
      responseType: 'blob'
    });
  }

  // =========================================================================
  // GESTION DES VERSEMENTS & COTISATIONS
  // =========================================================================

  initierVersement(dto: CreerVersementDto): Observable<Versement> {
    return this.http.post<Versement>(this.apiUrl, dto);
  }

  creerVersement(dto: CreerVersementDto): Observable<Versement> {
    return this.initierVersement(dto);
  }

  obtenirParReference(reference: string): Observable<Versement> {
    return this.http.get<Versement>(`${this.apiUrl}/${reference}`);
  }

  listerVersements(
    pupitre?: string,
    motif?: string,
    statut?: string,
    annee?: number,
    debut?: string,
    fin?: string
  ): Observable<Versement[]> {
    let params = new HttpParams();
    if (pupitre && pupitre !== 'TOUS') params = params.set('pupitre', pupitre);
    if (motif && motif !== 'TOUS') params = params.set('motif', motif);
    if (statut) params = params.set('statut', statut);
    if (annee) params = params.set('annee', annee.toString());
    if (debut) params = params.set('debut', debut);
    if (fin) params = params.set('fin', fin);

    return this.http.get<Versement[]>(this.apiUrl, { params });
  }

  obtenirStatistiques(): Observable<Statistiques> {
    const headers = this.getAuthHeaders();
    return this.http.get<Statistiques>(`${this.apiUrl}/transparence`, { headers }).pipe(
      catchError(err => {
        console.warn('Erreur récupération statistiques (accès protégé):', err);
        return of({
          totalCollecte: 0,
          nombreTotalVersements: 0,
          nombreVersementsValides: 0,
          totalParPupitre: {},
          totalParMotif: {},
          totalParOperateur: {},
          derniersVersements: []
        });
      })
    );
  }

  verifierPaiement(reference: string): Observable<Versement> {
    return this.http.post<Versement>(`${this.apiUrl}/${reference}/verifier`, {});
  }

  obtenirBilan(): Observable<BilanTresorerie> {
    const headers = this.getAuthHeaders();
    return this.http.get<BilanTresorerie>(`${this.apiUrl}/tresorerie/bilan`, { headers }).pipe(
      catchError(err => {
        console.warn('Erreur récupération bilan trésorerie:', err);
        return of({
          totalCollecteGeneral: 0,
          totalDecaisseGeneral: 0,
          soldeGeneral: 0,
          totalCollecteFondsSoutien: 0,
          totalDecaisseFondsSoutien: 0,
          soldeFondsSoutien: 0
        });
      })
    );
  }

  listerDecaissements(typeFonds?: string): Observable<Decaissement[]> {
    let params = new HttpParams();
    if (typeFonds && typeFonds !== 'TOUS') {
      params = params.set('typeFonds', typeFonds);
    }
    const headers = this.getAuthHeaders();
    return this.http.get<Decaissement[]>(`${this.apiUrl}/decaissements`, { params, headers }).pipe(
      catchError(err => {
        console.warn('Erreur récupération décaissements:', err);
        return of([]);
      })
    );
  }

  creerDecaissement(dto: CreerDecaissementDto): Observable<Decaissement> {
    const headers = this.getAuthHeaders();
    return this.http.post<Decaissement>(`${this.apiUrl}/decaissements`, dto, { headers });
  }

  supprimerDecaissement(id: number): Observable<{ succes: boolean; message: string }> {
    const headers = this.getAuthHeaders();
    return this.http.delete<{ succes: boolean; message: string }>(`${this.apiUrl}/decaissements/${id}`, { headers });
  }

  // =========================================================================
  // GESTION DES OPTIONS DE RUBRIQUES (ACTIONS & ÉVÉNEMENTS)
  // =========================================================================

  listerRubriquesOptions(tous: boolean = false): Observable<RubriqueOption[]> {
    let params = new HttpParams();
    if (tous) {
      params = params.set('tous', 'true');
    }
    return this.http.get<RubriqueOption[]>(this.optionsUrl, { params }).pipe(
      catchError(err => {
        console.warn('Erreur récupération rubriques options, chargement fallback:', err);
        return of([
          { typeRubrique: 'ACTION_SOCIALE', titre: 'Naissance', actif: true },
          { typeRubrique: 'ACTION_SOCIALE', titre: 'Mariage', actif: true },
          { typeRubrique: 'ACTION_SOCIALE', titre: 'Décès', actif: true },
          { typeRubrique: 'ACTION_CARITATIVE', titre: 'Don orphelinat', actif: true },
          { typeRubrique: 'ACTION_CARITATIVE', titre: 'Visite aux malades', actif: true },
          { typeRubrique: 'EVENEMENT', titre: 'Fête de fin d\'année', actif: true },
          { typeRubrique: 'EVENEMENT', titre: 'Anniversaire', actif: true }
        ] as RubriqueOption[]);
      })
    );
  }

  creerRubriqueOption(dto: CreerRubriqueOptionDto): Observable<RubriqueOption> {
    return this.http.post<RubriqueOption>(this.optionsUrl, dto, { headers: this.getAuthHeaders() });
  }

  modifierRubriqueOption(id: number, dto: Partial<CreerRubriqueOptionDto>): Observable<RubriqueOption> {
    return this.http.put<RubriqueOption>(`${this.optionsUrl}/${id}`, dto, { headers: this.getAuthHeaders() });
  }

  supprimerRubriqueOption(id: number): Observable<void> {
    return this.http.delete<void>(`${this.optionsUrl}/${id}`, { headers: this.getAuthHeaders() });
  }

  toggleRubriqueOption(id: number): Observable<RubriqueOption> {
    return this.http.patch<RubriqueOption>(`${this.optionsUrl}/${id}/toggle`, {}, { headers: this.getAuthHeaders() });
  }
}
