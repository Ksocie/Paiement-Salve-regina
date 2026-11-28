import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { VersementService } from '../services/versement.service';

export const adminGuard: CanActivateFn = (route, state) => {
  const versementService = inject(VersementService);
  const router = inject(Router);

  if (versementService.estConnecte() && versementService.estAdmin()) {
    return true;
  }

  // Si non admin, redirection vers les soldes de trésorerie
  return router.createUrlTree(['/tresorerie/soldes']);
};
