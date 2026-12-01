import { Component, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { PwaService } from '../../core/services/pwa.service';
import { QrModalService } from '../../core/services/qr-modal.service';
import { TranslationService } from '../../core/services/translation.service';
import { TranslatePipe } from '../../core/pipes/translate.pipe';

@Component({
  selector: 'app-header',
  standalone: true,
  imports: [CommonModule, TranslatePipe],
  templateUrl: './header.component.html'
})
export class HeaderComponent {
  private readonly pwaService = inject(PwaService);
  private readonly qrModalService = inject(QrModalService);
  readonly translationService = inject(TranslationService);

  ouvrirQrModal(): void {
    this.qrModalService.open();
  }

  installerPwa(): void {
    this.pwaService.installApp();
  }

  changerLangue(): void {
    this.translationService.toggleLang();
  }
}
