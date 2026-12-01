import { Component, HostListener, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { QrModalService } from '../../../core/services/qr-modal.service';
import { TranslatePipe } from '../../../core/pipes/translate.pipe';

@Component({
  selector: 'app-qr-modal',
  standalone: true,
  imports: [CommonModule, TranslatePipe],
  templateUrl: './qr-modal.component.html'
})
export class QrModalComponent {
  readonly qrService = inject(QrModalService);
  readonly lienCopie = signal<boolean>(false);

  @HostListener('window:keydown.escape')
  onEscape(): void {
    if (this.qrService.isOpen()) {
      this.fermer();
    }
  }

  fermer(): void {
    this.qrService.close();
  }

  async copierLien(): Promise<void> {
    try {
      if (navigator.clipboard) {
        await navigator.clipboard.writeText(this.qrService.shareUrl);
      } else {
        const input = document.createElement('input');
        input.value = this.qrService.shareUrl;
        document.body.appendChild(input);
        input.select();
        document.execCommand('copy');
        document.body.removeChild(input);
      }
      this.lienCopie.set(true);
      setTimeout(() => this.lienCopie.set(false), 2500);
    } catch {
      alert("Lien : " + this.qrService.shareUrl);
    }
  }

  async partager(): Promise<void> {
    if (typeof navigator !== 'undefined' && navigator.share) {
      try {
        await navigator.share({
          title: 'Chorale Salve Regina',
          text: 'Soutenez la Chorale Salve Regina (Cotisations & Dons en ligne) :',
          url: this.qrService.shareUrl
        });
      } catch (e: any) {
        if (e.name !== 'AbortError') {
          this.copierLien();
        }
      }
    } else {
      this.copierLien();
    }
  }
}
