// Herramientas para consultar servicios y decidir el acceso a una ruta.
import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';

import { AuthService } from '../services/auth';

// Comprueba la sesión y los permisos antes de abrir una pantalla.
export const accessGuard: CanActivateFn = (route) => {
  const auth = inject(AuthService);
  const router = inject(Router);

  // Si no existe sesión, informa al usuario y vuelve al inicio.
  if (!auth.currentUser().isAuthenticated) {
    auth.notice.set('Conéctate para abrir esta opción.');

    return router.createUrlTree(['/']);
  }

  // Lee los permisos declarados en la configuración de esa ruta.
  const permissions = route.data['permissions'] as
    | string[]
    | undefined;

  // Permite entrar si no se exige un permiso específico
  // o si la cuenta tiene al menos uno de los permisos indicados.
  return (
    !permissions?.length ||
    permissions.some((p) => auth.can(p)) ||
    router.createUrlTree(['/sin-acceso'])
  );
};