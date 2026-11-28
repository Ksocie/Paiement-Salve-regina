import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { HeaderComponent } from './components/header/header.component';
import { QrModalComponent } from './shared/components/qr-modal/qr-modal.component';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [CommonModule, RouterModule, HeaderComponent, QrModalComponent],
  templateUrl: './app.component.html'
})
export class AppComponent {
  title = 'Chorale Salve Regina';
}
