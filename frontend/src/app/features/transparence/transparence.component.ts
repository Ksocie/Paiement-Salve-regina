import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { VersementService } from '../../core/services/versement.service';
import { Statistiques } from '../../core/models/versement.model';
import { TranslatePipe } from '../../core/pipes/translate.pipe';

@Component({
  selector: 'app-transparence',
  standalone: true,
  imports: [CommonModule, TranslatePipe],
  templateUrl: './transparence.component.html'
})
export class TransparenceComponent implements OnInit {
  private readonly versementService = inject(VersementService);

  stats: Statistiques | null = null;
  pupitreStats: { nom: string; montant: number; pourcentage: number }[] = [];
  motifStats: { nom: string; montant: number }[] = [];
  operateurStats: { nom: string; montant: number }[] = [];

  ngOnInit(): void {
    this.versementService.obtenirStatistiques().subscribe({
      next: (s) => {
        this.stats = s;
        this.calculerGraphiques(s);
      }
    });
  }

  private calculerGraphiques(s: Statistiques): void {
    const total = s.totalCollecte || 0;

    this.pupitreStats = Object.entries(s.totalParPupitre || {})
      .filter(([_, montant]) => montant > 0)
      .map(([nom, montant]) => ({
        nom,
        montant,
        pourcentage: total > 0 ? Math.min(100, Math.round((montant / total) * 100)) : 0
      }));

    this.motifStats = Object.entries(s.totalParMotif || {})
      .filter(([_, montant]) => montant > 0)
      .map(([nom, montant]) => ({
        nom,
        montant
      }));

    this.operateurStats = Object.entries(s.totalParOperateur || {})
      .filter(([_, montant]) => montant > 0)
      .map(([nom, montant]) => ({
        nom,
        montant
      }));
  }
}
