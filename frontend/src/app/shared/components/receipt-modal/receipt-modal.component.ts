import { Component, EventEmitter, HostListener, Input, OnDestroy, OnInit, Output, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Subscription, interval } from 'rxjs';
import { Versement } from '../../../core/models/versement.model';
import { VersementService } from '../../../core/services/versement.service';
import { TranslatePipe } from '../../../core/pipes/translate.pipe';

@Component({
  selector: 'app-receipt-modal',
  standalone: true,
  imports: [CommonModule, TranslatePipe],
  templateUrl: './receipt-modal.component.html'
})
export class ReceiptModalComponent implements OnInit, OnDestroy {
  @Input() versement: Versement | null = null;
  @Output() fermer = new EventEmitter<void>();

  private readonly versementService = inject(VersementService);
  private pollSub?: Subscription;

  ngOnInit(): void {
    this.demarrerPollingSiEnAttente();
  }

  ngOnDestroy(): void {
    this.arreterPolling();
  }

  @HostListener('window:focus')
  onWindowFocus(): void {
    // Dès que l'utilisateur revient de l'app Wave ou de la page GeniusPay
    if (this.versement && this.versement.statut === 'EN_ATTENTE') {
      this.verifierPaiement();
    }
  }

  fermerModal(): void {
    this.arreterPolling();
    this.fermer.emit();
  }

  estExpire(): boolean {
    if (!this.versement || !this.versement.dateCreation) return false;
    const created = new Date(this.versement.dateCreation).getTime();
    const now = Date.now();
    return (now - created) > (5 * 60 * 1000);
  }

  private demarrerPollingSiEnAttente(): void {
    if (this.versement && this.versement.statut === 'EN_ATTENTE' && !this.estExpire()) {
      this.arreterPolling();
      // Vérification toutes les 2.5 secondes
      this.pollSub = interval(2500).subscribe(() => {
        if (!this.versement || this.versement.statut !== 'EN_ATTENTE' || this.estExpire()) {
          this.arreterPolling();
          return;
        }
        this.verifierPaiement();
      });
    }
  }

  private arreterPolling(): void {
    if (this.pollSub) {
      this.pollSub.unsubscribe();
      this.pollSub = undefined;
    }
  }

  verifierPaiement(): void {
    if (!this.versement) return;
    this.versementService.verifierPaiement(this.versement.reference).subscribe({
      next: (res) => {
        if (res) {
          this.versement = res;
          if (res.statut === 'VALIDE' || res.statut === 'ANNULE') {
            this.arreterPolling();
          }
        }
      },
      error: () => {}
    });
  }

  enPartage = false;

  imprimer(): void {
    window.print();
  }

  async partager(): Promise<void> {
    await this.partagerImage();
  }

  async partagerImage(): Promise<void> {
    if (!this.versement) return;
    this.enPartage = true;

    try {
      const blob = await this.genererImageRecu();
      const nomFichier = `Recu_SalveRegina_${this.versement.reference}.png`;
      const file = new File([blob], nomFichier, { type: 'image/png' });

      // 1. Essai de partage direct de l'image (WhatsApp, Telegram, iOS/Android share sheet)
      if (typeof navigator !== 'undefined' && navigator.canShare && navigator.canShare({ files: [file] })) {
        try {
          await navigator.share({
            files: [file],
            title: `Reçu Salve Regina - ${this.versement.reference}`,
            text: `Reçu officiel de versement (${this.versement.montant?.toLocaleString('fr-FR')} FCFA) pour ${this.versement.nomDonateur}.`
          });
          this.enPartage = false;
          return;
        } catch (err: any) {
          if (err.name === 'AbortError') {
            // L'utilisateur a simplement fermé le panneau de partage
            this.enPartage = false;
            return;
          }
        }
      }

      // 2. Si le partage de fichier n'est pas supporté (ex: desktop), on télécharge l'image
      this.declencherTelechargementBlob(blob, nomFichier);
      alert('L\'image officielle de votre reçu a été générée et téléchargée ! Vous pouvez la partager directement sur WhatsApp.');
    } catch (e) {
      console.error('Erreur génération image reçu:', e);
      alert('Impossible de générer l\'image du reçu. Référence: ' + this.versement.reference);
    } finally {
      this.enPartage = false;
    }
  }

  async telechargerImage(): Promise<void> {
    if (!this.versement) return;
    try {
      const blob = await this.genererImageRecu();
      const nomFichier = `Recu_SalveRegina_${this.versement.reference}.png`;
      this.declencherTelechargementBlob(blob, nomFichier);
    } catch (e) {
      console.error('Erreur téléchargement image reçu:', e);
    }
  }

  private declencherTelechargementBlob(blob: Blob, nomFichier: string): void {
    const url = URL.createObjectURL(blob);
    const a = document.createElement('a');
    a.href = url;
    a.download = nomFichier;
    document.body.appendChild(a);
    a.click();
    document.body.removeChild(a);
    URL.revokeObjectURL(url);
  }

  genererImageRecu(): Promise<Blob> {
    return new Promise((resolve, reject) => {
      if (!this.versement) {
        return reject(new Error('Aucun versement'));
      }
      const v = this.versement;
      const width = 720;
      const height = 980;

      const canvas = document.createElement('canvas');
      canvas.width = width;
      canvas.height = height;
      const ctx = canvas.getContext('2d');
      if (!ctx) {
        return reject(new Error('Contexte Canvas inaccessible'));
      }

      // 1. Fond blanc pur
      ctx.fillStyle = '#FFFFFF';
      ctx.fillRect(0, 0, width, height);

      // 2. Bordure double dorée et bleue extérieure
      ctx.strokeStyle = '#D97706';
      ctx.lineWidth = 4;
      this.dessinerRectArrondi(ctx, 12, 12, width - 24, height - 24, 20);
      ctx.stroke();

      ctx.strokeStyle = '#1E3A8A';
      ctx.lineWidth = 1.5;
      this.dessinerRectArrondi(ctx, 18, 18, width - 36, height - 36, 16);
      ctx.stroke();

      // 3. En-tête : Croix / Emblème et Titre
      ctx.textAlign = 'center';

      // Croix sacrée
      ctx.fillStyle = '#D97706';
      ctx.font = 'bold 22px "Segoe UI", Arial, sans-serif';
      ctx.fillText('✟', width / 2, 58);

      // Nom de la chorale
      ctx.fillStyle = '#1A365D';
      ctx.font = 'bold 28px "Segoe UI", Arial, sans-serif';
      ctx.fillText('CHORALE SALVE REGINA', width / 2, 95);

      // Devise
      ctx.fillStyle = '#64748B';
      ctx.font = 'italic 14px "Segoe UI", Arial, sans-serif';
      ctx.fillText('« Qui bene cantat, bis orat » • Paroisse Saint-Jean d\'Abidjan', width / 2, 120);

      // Badge Pilule Statut
      const estValide = v.statut === 'VALIDE';
      const badgeText = estValide ? '✔ REÇU NUMÉRIQUE OFFICIEL • VALIDÉ' : '⏳ PAIEMENT EN ATTENTE';
      const badgeY = 142;
      const badgeW = 340;
      const badgeH = 32;
      const badgeX = (width - badgeW) / 2;

      ctx.fillStyle = estValide ? '#D1FAE5' : '#FEF3C7';
      this.dessinerRectArrondi(ctx, badgeX, badgeY, badgeW, badgeH, 16);
      ctx.fill();

      ctx.strokeStyle = estValide ? '#10B981' : '#F59E0B';
      ctx.lineWidth = 1.5;
      this.dessinerRectArrondi(ctx, badgeX, badgeY, badgeW, badgeH, 16);
      ctx.stroke();

      ctx.fillStyle = estValide ? '#065F46' : '#92400E';
      ctx.font = 'bold 12px "Segoe UI", Arial, sans-serif';
      ctx.fillText(badgeText, width / 2, badgeY + 21);

      // 4. Carte intérieure de détail (gris très clair arrondi)
      const cardX = 40;
      const cardY = 195;
      const cardW = width - 80;
      const cardH = 635;

      ctx.fillStyle = '#F8FAFC';
      this.dessinerRectArrondi(ctx, cardX, cardY, cardW, cardH, 16);
      ctx.fill();

      ctx.strokeStyle = '#E2E8F0';
      ctx.lineWidth = 1.5;
      this.dessinerRectArrondi(ctx, cardX, cardY, cardW, cardH, 16);
      ctx.stroke();

      // Référence Versement (haut de carte)
      ctx.fillStyle = '#1E3A8A';
      ctx.font = 'bold 16px "Courier New", monospace, sans-serif';
      ctx.textAlign = 'left';
      ctx.fillText(`RÉFÉRENCE : ${v.reference}`, cardX + 24, cardY + 36);

      // Ligne séparatrice
      ctx.strokeStyle = '#E2E8F0';
      ctx.lineWidth = 1;
      ctx.beginPath();
      ctx.moveTo(cardX + 20, cardY + 54);
      ctx.lineTo(cardX + cardW - 20, cardY + 54);
      ctx.stroke();

      // Lignes de données
      const dateText = v.dateCreation ? new Date(v.dateCreation).toLocaleString('fr-FR', {
        day: '2-digit', month: '2-digit', year: 'numeric', hour: '2-digit', minute: '2-digit'
      }) : '—';

      const lignes: { label: string; val: string; boldVal?: boolean; colorVal?: string }[] = [
        { label: 'Donateur / Choriste', val: v.nomDonateur || 'Anonyme', boldVal: true },
        { label: 'Pupitre', val: v.pupitreLibelle || v.pupitre || 'Choriste', colorVal: '#1E3A8A', boldVal: true },
        { label: 'Rubrique', val: v.rubriqueLibelle || v.rubrique || v.motifLibelle || v.motif || 'Cotisation', colorVal: '#1A365D', boldVal: true }
      ];

      if (v.campagne && v.campagne !== (v.rubriqueLibelle || v.motifLibelle)) {
        lignes.push({ label: 'Précision / Motif', val: v.campagne });
      }

      if (v.commentaire && !v.commentaire.startsWith('Versement ')) {
        lignes.push({ label: 'Commentaire', val: v.commentaire });
      }

      lignes.push({ label: 'Moyen de paiement', val: v.operateurLibelle || v.operateur || 'Mobile Money', colorVal: '#D97706', boldVal: true });
      lignes.push({ label: 'Date & Heure', val: dateText });

      let currentY = cardY + 90;
      const lineHeight = 42;

      for (const row of lignes) {
        ctx.textAlign = 'left';
        ctx.fillStyle = '#64748B';
        ctx.font = '14px "Segoe UI", Arial, sans-serif';
        ctx.fillText(row.label, cardX + 24, currentY);

        ctx.textAlign = 'right';
        ctx.fillStyle = row.colorVal || '#0F172A';
        ctx.font = (row.boldVal ? 'bold ' : '') + '15px "Segoe UI", Arial, sans-serif';

        // Truncate if too long
        let valText = row.val;
        if (ctx.measureText(valText).width > 340) {
          while (ctx.measureText(valText + '...').width > 340 && valText.length > 5) {
            valText = valText.substring(0, valText.length - 1);
          }
          valText += '...';
        }
        ctx.fillText(valText, cardX + cardW - 24, currentY);

        // Fine ligne pointillée
        ctx.strokeStyle = '#F1F5F9';
        ctx.lineWidth = 1;
        ctx.beginPath();
        ctx.moveTo(cardX + 24, currentY + 12);
        ctx.lineTo(cardX + cardW - 24, currentY + 12);
        ctx.stroke();

        currentY += lineHeight;
      }

      // Bloc Montant Réglé (Mis en valeur)
      const boxMontantY = cardY + cardH - 145;
      const boxMontantH = 115;
      const boxMontantW = cardW - 48;
      const boxMontantX = cardX + 24;

      ctx.fillStyle = '#EFF6FF';
      this.dessinerRectArrondi(ctx, boxMontantX, boxMontantY, boxMontantW, boxMontantH, 14);
      ctx.fill();

      ctx.strokeStyle = '#BFDBFE';
      ctx.lineWidth = 1.5;
      this.dessinerRectArrondi(ctx, boxMontantX, boxMontantY, boxMontantW, boxMontantH, 14);
      ctx.stroke();

      ctx.textAlign = 'center';
      ctx.fillStyle = '#2563EB';
      ctx.font = 'bold 12px "Segoe UI", Arial, sans-serif';
      ctx.fillText('MONTANT TOTAL RÉGLÉ', width / 2, boxMontantY + 32);

      ctx.fillStyle = '#1E3A8A';
      ctx.font = 'bold 36px "Segoe UI", Arial, sans-serif';
      const montantFmt = (v.montant || 0).toLocaleString('fr-FR') + ' FCFA';
      ctx.fillText(montantFmt, width / 2, boxMontantY + 80);

      // 5. Pied de page sécurisé
      ctx.textAlign = 'center';
      ctx.fillStyle = '#64748B';
      ctx.font = '11px "Segoe UI", Arial, sans-serif';
      ctx.fillText('Document officiel numérique scellé • Conforme aux registres paroissiaux', width / 2, cardY + cardH + 34);

      ctx.fillStyle = '#94A3B8';
      ctx.font = '10px "Segoe UI", Arial, sans-serif';
      ctx.fillText('Célébration du Grand Jubilé des 20 Ans de Grâce (2006 - 2026) • Chorale Salve Regina', width / 2, cardY + cardH + 52);

      // Barre dorée finale
      ctx.fillStyle = '#D97706';
      ctx.fillRect(width / 2 - 80, height - 38, 160, 4);

      // Conversion en Blob PNG
      canvas.toBlob((blob) => {
        if (blob) {
          resolve(blob);
        } else {
          reject(new Error('Échec génération blob'));
        }
      }, 'image/png');
    });
  }

  private dessinerRectArrondi(ctx: CanvasRenderingContext2D, x: number, y: number, w: number, h: number, r: number): void {
    ctx.beginPath();
    ctx.moveTo(x + r, y);
    ctx.lineTo(x + w - r, y);
    ctx.quadraticCurveTo(x + w, y, x + w, y + r);
    ctx.lineTo(x + w, y + h - r);
    ctx.quadraticCurveTo(x + w, y + h, x + w - r, y + h);
    ctx.lineTo(x + r, y + h);
    ctx.quadraticCurveTo(x, y + h, x, y + h - r);
    ctx.lineTo(x, y + r);
    ctx.quadraticCurveTo(x, y, x + r, y);
    ctx.closePath();
  }
}
