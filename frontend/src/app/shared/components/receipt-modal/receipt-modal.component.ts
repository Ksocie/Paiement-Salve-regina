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
      const width = 720;
      const height = 860;

      const canvas = document.createElement('canvas');
      canvas.width = width;
      canvas.height = height;
      const ctx = canvas.getContext('2d');
      if (!ctx) {
        return reject(new Error('Contexte Canvas inaccessible'));
      }

      const textColor = '#1F2937'; // Couleur unique sobre pour tout le texte du reçu
      const isEn = this.translationService.lang() === 'en';

      // 1. Fond chaud crème / parchemin (moins blanc / moins pâle)
      ctx.fillStyle = '#EFE8D8';
      ctx.fillRect(0, 0, width, height);

      // 2. Bordure simple sobre
      ctx.strokeStyle = '#B8AD99';
      ctx.lineWidth = 2;
      this.dessinerRectArrondi(ctx, 16, 16, width - 32, height - 32, 16);
      ctx.stroke();

      // 3. En-tête : Croix, Nom et Devise (couleur unique)
      ctx.textAlign = 'center';
      ctx.fillStyle = textColor;

      ctx.font = 'bold 22px "Segoe UI", Arial, sans-serif';
      ctx.fillText('✟', width / 2, 58);

      ctx.font = 'bold 28px "Segoe UI", Arial, sans-serif';
      ctx.fillText(isEn ? 'SALVE REGINA CHOIR' : 'CHORALE SALVE REGINA', width / 2, 95);

      ctx.font = 'italic 14px "Segoe UI", Arial, sans-serif';
      ctx.fillText('« Qui bene cantat, bis orat » • Paroisse Saint-Jean d\'Abidjan', width / 2, 120);

      // Badge Statut sobre (même couleur de texte)
      const estValide = v.statut === 'VALIDE';
      const badgeText = estValide
        ? (isEn ? '✔ OFFICIAL RECEIPT • VALIDATED' : '✔ REÇU NUMÉRIQUE OFFICIEL • VALIDÉ')
        : (isEn ? '⏳ PAYMENT PENDING' : '⏳ PAIEMENT EN ATTENTE');
      const badgeY = 142;
      const badgeW = 350;
      const badgeH = 32;
      const badgeX = (width - badgeW) / 2;

      ctx.fillStyle = '#E3DAC6';
      this.dessinerRectArrondi(ctx, badgeX, badgeY, badgeW, badgeH, 16);
      ctx.fill();

      ctx.strokeStyle = '#B8AD99';
      ctx.lineWidth = 1.5;
      this.dessinerRectArrondi(ctx, badgeX, badgeY, badgeW, badgeH, 16);
      ctx.stroke();

      ctx.fillStyle = textColor;
      ctx.font = 'bold 12px "Segoe UI", Arial, sans-serif';
      ctx.fillText(badgeText, width / 2, badgeY + 21);

      // 4. Carte intérieure de détail
      const cardX = 40;
      const cardY = 195;
      const cardW = width - 80;
      const cardH = 625;

      ctx.fillStyle = '#FAF6EC';
      this.dessinerRectArrondi(ctx, cardX, cardY, cardW, cardH, 16);
      ctx.fill();

      ctx.strokeStyle = '#CFC5B1';
      ctx.lineWidth = 1.5;
      this.dessinerRectArrondi(ctx, cardX, cardY, cardW, cardH, 16);
      ctx.stroke();

      // Référence Versement (haut de carte)
      ctx.fillStyle = textColor;
      ctx.font = 'bold 16px "Courier New", monospace, sans-serif';
      ctx.textAlign = 'left';
      ctx.fillText(`${isEn ? 'REFERENCE' : 'RÉFÉRENCE'} : ${v.reference}`, cardX + 24, cardY + 36);

      // Ligne séparatrice
      ctx.strokeStyle = '#D8D0BE';
      ctx.lineWidth = 1;
      ctx.beginPath();
      ctx.moveTo(cardX + 20, cardY + 54);
      ctx.lineTo(cardX + cardW - 20, cardY + 54);
      ctx.stroke();

      // Lignes de données
      const dateText = v.dateCreation ? new Date(v.dateCreation).toLocaleString(isEn ? 'en-GB' : 'fr-FR', {
        day: '2-digit', month: '2-digit', year: 'numeric', hour: '2-digit', minute: '2-digit'
      }) : '—';

      const lignes: { label: string; val: string; boldVal?: boolean }[] = [
        { label: this.translationService.t('RECEIPT.DONOR'), val: v.nomDonateur || (isEn ? 'Anonymous' : 'Anonyme'), boldVal: true },
        { label: this.translationService.t('RECEIPT.PUPITRE'), val: v.pupitreLibelle || v.pupitre || 'Choriste', boldVal: true },
        { label: this.translationService.t('RECEIPT.CATEGORY'), val: v.rubriqueLibelle || v.rubrique || v.motifLibelle || v.motif || 'Cotisation', boldVal: true }
      ];

      if (v.campagne && v.campagne !== (v.rubriqueLibelle || v.motifLibelle)) {
        lignes.push({ label: isEn ? 'Details / Reason' : 'Précision / Motif', val: v.campagne });
      }

      if (v.commentaire && !v.commentaire.startsWith('Versement ')) {
        lignes.push({ label: isEn ? 'Comment' : 'Commentaire', val: v.commentaire });
      }

      lignes.push({ label: this.translationService.t('RECEIPT.OPERATOR'), val: v.operateurLibelle || v.operateur || 'Mobile Money', boldVal: true });
      lignes.push({ label: this.translationService.t('RECEIPT.DATE'), val: dateText });

      let currentY = cardY + 90;
      const lineHeight = 42;

      for (const row of lignes) {
        ctx.textAlign = 'left';
        ctx.fillStyle = textColor;
        ctx.font = '14px "Segoe UI", Arial, sans-serif';
        ctx.fillText(row.label, cardX + 24, currentY);

        ctx.textAlign = 'right';
        ctx.fillStyle = textColor;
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

        // Fine ligne séparatrice
        ctx.strokeStyle = '#E5DEC9';
        ctx.lineWidth = 1;
        ctx.beginPath();
        ctx.moveTo(cardX + 24, currentY + 12);
        ctx.lineTo(cardX + cardW - 24, currentY + 12);
        ctx.stroke();

        currentY += lineHeight;
      }

      // Bloc Montant Réglé (sobre, même couleur de texte)
      const boxMontantY = cardY + cardH - 140;
      const boxMontantH = 112;
      const boxMontantW = cardW - 48;
      const boxMontantX = cardX + 24;

      ctx.fillStyle = '#EDE5D2';
      this.dessinerRectArrondi(ctx, boxMontantX, boxMontantY, boxMontantW, boxMontantH, 14);
      ctx.fill();

      ctx.strokeStyle = '#C7BCA4';
      ctx.lineWidth = 1.5;
      this.dessinerRectArrondi(ctx, boxMontantX, boxMontantY, boxMontantW, boxMontantH, 14);
      ctx.stroke();

      ctx.textAlign = 'center';
      ctx.fillStyle = textColor;
      ctx.font = 'bold 12px "Segoe UI", Arial, sans-serif';
      ctx.fillText(isEn ? 'TOTAL AMOUNT PAID' : 'MONTANT TOTAL RÉGLÉ', width / 2, boxMontantY + 32);

      ctx.fillStyle = textColor;
      ctx.font = 'bold 36px "Segoe UI", Arial, sans-serif';
      const montantFmt = (v.montant || 0).toLocaleString(isEn ? 'en-US' : 'fr-FR') + ' FCFA';
      ctx.fillText(montantFmt, width / 2, boxMontantY + 80);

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
