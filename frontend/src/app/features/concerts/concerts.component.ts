import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { TranslatePipe } from '../../core/pipes/translate.pipe';

@Component({
  selector: 'app-concerts',
  standalone: true,
  imports: [CommonModule, RouterModule, TranslatePipe],
  templateUrl: './concerts.component.html'
})
export class ConcertsComponent {}
