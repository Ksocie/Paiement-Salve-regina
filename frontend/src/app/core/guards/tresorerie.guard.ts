import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { VersementService } from '../services/versement.service';

export const tresorerieGuard: CanActivateFn = (route, state) => {
  const versementService = inject(VersementService);
  const router = inject(Router);

  if (versementService.estConnecte()) {
    return true;
  }

  return router.createUrlTree(['/connexion'], {
    queryParams: { returnUrl: state.url }
  });
};
