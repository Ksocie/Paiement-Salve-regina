import { Component, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { PwaService } from '../../core/services/pwa.service';
import { QrModalService } from '../../core/services/qr-modal.service';

@Component({
  selector: 'app-header',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './header.component.html'
})
export class HeaderComponent {
  private readonly pwaService = inject(PwaService);
  private readonly qrModalService = inject(QrModalService);

  ouvrirQrModal(): void {
    this.qrModalService.open();
  }

  installerPwa(): void {
    this.pwaService.installApp();
  }
}
