import { Component, EventEmitter, HostListener, Input, OnDestroy, OnInit, Output, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Subscription, interval } from 'rxjs';
import { Versement } from '../../../core/models/versement.model';
import { VersementService } from '../../../core/services/versement.service';
import { TranslationService } from '../../../core/services/translation.service';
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
  private readonly translationService = inject(TranslationService);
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
      const isEn = this.translationService.lang() === 'en';
      const estValide = v.statut === 'VALIDE';

      // Préparer les lignes dynamiques d'abord pour calculer la hauteur exacte (aucun vide)
      const dateText = v.dateCreation ? new Date(v.dateCreation).toLocaleString(isEn ? 'en-GB' : 'fr-FR', {
        day: '2-digit', month: '2-digit', year: 'numeric', hour: '2-digit', minute: '2-digit'
      }) : '—';

      type LedgerRow = { label: string; val: string; type?: 'bold' | 'pupitre' | 'italic' | 'operator' | 'mono' | 'normal' };
      const lignes: LedgerRow[] = [
        { label: this.translationService.t('RECEIPT.DONOR'), val: v.nomDonateur || (isEn ? 'Anonymous' : 'Anonyme'), type: 'bold' },
        { label: this.translationService.t('RECEIPT.PUPITRE'), val: v.pupitreLibelle || v.pupitre || 'Choriste', type: 'pupitre' },
        { label: this.translationService.t('RECEIPT.CATEGORY'), val: v.rubriqueLibelle || v.rubrique || v.motifLibelle || v.motif || 'Cotisation', type: 'bold' }
      ];

      if (v.campagne && v.campagne !== (v.rubriqueLibelle || v.motifLibelle)) {
        lignes.push({ label: isEn ? 'Details / Reason' : 'Précision / Motif', val: v.campagne, type: 'normal' });
      }

      if (v.commentaire && !v.commentaire.startsWith('Versement ')) {
        lignes.push({ label: isEn ? 'Comment' : 'Commentaire', val: v.commentaire, type: 'italic' });
      }

      lignes.push({ label: this.translationService.t('RECEIPT.OPERATOR'), val: v.operateurLibelle || v.operateur || 'Mobile Money', type: 'operator' });
      lignes.push({ label: this.translationService.t('RECEIPT.DATE'), val: dateText, type: 'mono' });

      const width = 560;
      const padX = 36;
      const headerHeight = 212;
      const heroHeight = 104;
      const rowHeight = 46;
      const footerHeight = 62;
      const height = headerHeight + heroHeight + 24 + (lignes.length * rowHeight) + footerHeight;

      const canvas = document.createElement('canvas');
      canvas.width = width;
      canvas.height = height;
      const ctx = canvas.getContext('2d');
      if (!ctx) {
        return reject(new Error('Contexte Canvas inaccessible'));
      }

      // Palette exacte de la maquette
      const ink = '#171C26';
      const inkMuted = '#5E6675';
      const crimson = '#6D1D2A';
      const gold = '#B38B45';
      const goldSoft = '#D8C292';
      const alabaster = '#FCFBF8';
      const alabasterWarm = '#F5F0E6';
      const borderWarm = '#E6DEC8';

      // 1. Fond Alabaster avec bords arrondis et bordure chaude
      ctx.clearRect(0, 0, width, height);
      ctx.save();
      this.dessinerRectArrondi(ctx, 1, 1, width - 2, height - 2, 20);
      ctx.clip();

      ctx.fillStyle = alabaster;
      ctx.fillRect(0, 0, width, height);

      // Barre supérieure dégradée Crimson -> Gold -> Crimson
      const topGrad = ctx.createLinearGradient(0, 0, width, 0);
      topGrad.addColorStop(0, crimson);
      topGrad.addColorStop(0.5, gold);
      topGrad.addColorStop(1, crimson);
      ctx.fillStyle = topGrad;
      ctx.fillRect(0, 0, width, 7);

      // 2. Monogramme circulaire "SR" (sans croix)
      const cx = width / 2;
      ctx.beginPath();
      ctx.arc(cx, 54, 24, 0, Math.PI * 2);
      ctx.fillStyle = alabasterWarm;
      ctx.fill();
      ctx.strokeStyle = goldSoft;
      ctx.lineWidth = 1.5;
      ctx.stroke();

      ctx.textAlign = 'center';
      ctx.fillStyle = crimson;
      ctx.font = 'italic bold 19px Georgia, "Times New Roman", serif';
      ctx.fillText('SR', cx, 61);

      // Titre & Devise (sans Paroisse Saint-Jean d'Abidjan)
      ctx.fillStyle = ink;
      ctx.font = 'bold 26px Georgia, "Times New Roman", serif';
      ctx.fillText(isEn ? 'SALVE REGINA CHOIR' : 'CHORALE SALVE REGINA', cx, 106);

      ctx.fillStyle = gold;
      ctx.font = 'italic 16px Georgia, "Times New Roman", serif';
      ctx.fillText('« Qui bene cantat, bis orat »', cx, 130);

      // 3. Pilule Statut avec icône vectorielle dessinée (pas de caractère Unicode carré)
      const badgeText = estValide
        ? (isEn ? 'OFFICIAL DIGITAL RECEIPT · VALIDATED' : 'REÇU NUMÉRIQUE OFFICIEL · VALIDÉ')
        : (isEn ? 'PAYMENT PENDING' : 'PAIEMENT EN ATTENTE');
      ctx.font = 'bold 10.5px "Segoe UI", Arial, sans-serif';
      const textW = ctx.measureText(badgeText).width;
      const badgeW = textW + 44;
      const badgeH = 28;
      const badgeX = cx - badgeW / 2;
      const badgeY = 148;

      ctx.fillStyle = estValide ? '#ECFDF5' : '#FEF3C7';
      this.dessinerRectArrondi(ctx, badgeX, badgeY, badgeW, badgeH, 14);
      ctx.fill();
      ctx.strokeStyle = estValide ? '#A7F3D0' : '#FCD34D';
      ctx.lineWidth = 1.2;
      this.dessinerRectArrondi(ctx, badgeX, badgeY, badgeW, badgeH, 14);
      ctx.stroke();

      // Icône check vectorielle
      const iconX = badgeX + 17;
      const iconY = badgeY + badgeH / 2;
      ctx.beginPath();
      ctx.arc(iconX, iconY, 7, 0, Math.PI * 2);
      ctx.fillStyle = estValide ? '#059669' : '#D97706';
      ctx.fill();
      if (estValide) {
        ctx.strokeStyle = '#FFFFFF';
        ctx.lineWidth = 1.8;
        ctx.lineCap = 'round';
        ctx.lineJoin = 'round';
        ctx.beginPath();
        ctx.moveTo(iconX - 3.2, iconY + 0.2);
        ctx.lineTo(iconX - 0.8, iconY + 2.6);
        ctx.lineTo(iconX + 3.5, iconY - 2.3);
        ctx.stroke();
      }

      ctx.fillStyle = estValide ? '#065F46' : '#92400E';
      ctx.textAlign = 'left';
      ctx.fillText(badgeText, iconX + 13, badgeY + 18);

      // Ligne séparatrice sous en-tête
      ctx.strokeStyle = borderWarm;
      ctx.lineWidth = 1;
      ctx.beginPath();
      ctx.moveTo(padX, 194);
      ctx.lineTo(width - padX, 194);
      ctx.stroke();

      // 4. Bloc Hero Montant & Référence (Crimson avec halo doré subtil)
      const heroX = padX;
      const heroY = 212;
      const heroW = width - padX * 2;
      this.dessinerRectArrondi(ctx, heroX, heroY, heroW, heroHeight, 14);
      ctx.fillStyle = crimson;
      ctx.fill();

      ctx.save();
      this.dessinerRectArrondi(ctx, heroX, heroY, heroW, heroHeight, 14);
      ctx.clip();
      const glow = ctx.createRadialGradient(heroX + heroW * 0.9, heroY + 10, 5, heroX + heroW * 0.9, heroY + 10, 170);
      glow.addColorStop(0, 'rgba(216, 194, 146, 0.22)');
      glow.addColorStop(1, 'rgba(216, 194, 146, 0)');
      ctx.fillStyle = glow;
      ctx.fillRect(heroX, heroY, heroW, heroHeight);
      ctx.restore();

      // Gauche : Montant total réglé
      ctx.textAlign = 'left';
      ctx.fillStyle = goldSoft;
      ctx.font = 'bold 10.5px "Segoe UI", Arial, sans-serif';
      ctx.fillText(isEn ? 'TOTAL AMOUNT PAID' : 'MONTANT TOTAL RÉGLÉ', heroX + 22, heroY + 32);

      const montantStr = (v.montant || 0).toLocaleString(isEn ? 'en-US' : 'fr-FR');
      ctx.fillStyle = '#FFFFFF';
      ctx.font = 'bold 34px "Segoe UI", Arial, sans-serif';
      ctx.fillText(montantStr, heroX + 22, heroY + 74);
      const mWidth = ctx.measureText(montantStr).width;

      ctx.fillStyle = goldSoft;
      ctx.font = 'bold 15px "Segoe UI", Arial, sans-serif';
      ctx.fillText(' FCFA', heroX + 22 + mWidth + 2, heroY + 74);

      // Droite : Référence
      ctx.textAlign = 'right';
      ctx.fillStyle = goldSoft;
      ctx.font = 'bold 10.5px "Segoe UI", Arial, sans-serif';
      ctx.fillText(isEn ? 'REFERENCE' : 'RÉFÉRENCE', heroX + heroW - 22, heroY + 42);

      ctx.fillStyle = '#FFFFFF';
      ctx.font = 'bold 13.5px "Courier New", monospace, sans-serif';
      ctx.fillText(v.reference || '', heroX + heroW - 22, heroY + 66);

      // 5. Lignes structurées
      let currentY = heroY + heroHeight + 42;
      for (let i = 0; i < lignes.length; i++) {
        const row = lignes[i];
        ctx.textAlign = 'left';
        ctx.fillStyle = inkMuted;
        ctx.font = '500 13.5px "Segoe UI", Arial, sans-serif';
        ctx.fillText(row.label, padX, currentY);

        let valText = row.val;
        const maxValW = width - padX * 2 - 170;
        if (row.type === 'pupitre') {
          ctx.font = 'bold 12px "Segoe UI", Arial, sans-serif';
          const tw = ctx.measureText(valText).width;
          const pw = tw + 22;
          const ph = 24;
          const px = width - padX - pw;
          const py = currentY - 17;
          ctx.fillStyle = alabasterWarm;
          this.dessinerRectArrondi(ctx, px, py, pw, ph, 6);
          ctx.fill();
          ctx.strokeStyle = borderWarm;
          ctx.lineWidth = 1;
          this.dessinerRectArrondi(ctx, px, py, pw, ph, 6);
          ctx.stroke();

          ctx.textAlign = 'center';
          ctx.fillStyle = crimson;
          ctx.fillText(valText, px + pw / 2, currentY - 1);
        } else if (row.type === 'operator') {
          ctx.font = 'bold 13.5px "Segoe UI", Arial, sans-serif';
          const tw = ctx.measureText(valText).width;
          ctx.beginPath();
          ctx.arc(width - padX - tw - 12, currentY - 4, 4.5, 0, Math.PI * 2);
          ctx.fillStyle = '#1BA8F0';
          ctx.fill();

          ctx.textAlign = 'right';
          ctx.fillStyle = ink;
          ctx.fillText(valText, width - padX, currentY);
        } else {
          ctx.font = row.type === 'bold'
            ? 'bold 13.5px "Segoe UI", Arial, sans-serif'
            : row.type === 'italic'
              ? 'italic 13.5px "Segoe UI", Arial, sans-serif'
              : row.type === 'mono'
                ? '600 12.5px "Courier New", monospace, sans-serif'
                : '500 13.5px "Segoe UI", Arial, sans-serif';

          if (ctx.measureText(valText).width > maxValW) {
            while (ctx.measureText(valText + '...').width > maxValW && valText.length > 5) {
              valText = valText.substring(0, valText.length - 1);
            }
            valText += '...';
          }
          ctx.textAlign = 'right';
          ctx.fillStyle = ink;
          ctx.fillText(valText, width - padX, currentY);
        }

        if (i < lignes.length - 1) {
          ctx.strokeStyle = '#EFECE4';
          ctx.lineWidth = 1;
          ctx.beginPath();
          ctx.moveTo(padX, currentY + 15);
          ctx.lineTo(width - padX, currentY + 15);
          ctx.stroke();
        }
        currentY += rowHeight;
      }

      // 6. Pied de page avec ligne pointillée
      const footerLineY = height - 48;
      ctx.save();
      ctx.setLineDash([4, 4]);
      ctx.strokeStyle = borderWarm;
      ctx.lineWidth = 1;
      ctx.beginPath();
      ctx.moveTo(padX, footerLineY);
      ctx.lineTo(width - padX, footerLineY);
      ctx.stroke();
      ctx.restore();

      ctx.textAlign = 'center';
      ctx.fillStyle = inkMuted;
      ctx.font = '11px "Segoe UI", Arial, sans-serif';
      ctx.fillText(
        isEn ? 'Authenticated document · Salve Regina Choir Treasury' : 'Document authentifié · Trésorerie de la Chorale Salve Regina',
        cx,
        height - 22
      );

      ctx.restore();

      // Bordure extérieure arrondie
      ctx.strokeStyle = borderWarm;
      ctx.lineWidth = 2;
      this.dessinerRectArrondi(ctx, 1, 1, width - 2, height - 2, 20);
      ctx.stroke();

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
