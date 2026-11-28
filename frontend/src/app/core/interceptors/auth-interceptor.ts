// Tipos y herramientas para interceptar peticiones y respuestas HTTP.
import {
  HttpErrorResponse,
  HttpInterceptorFn,
} from '@angular/common/http';
import { inject } from '@angular/core';
import { catchError, throwError } from 'rxjs';

import { AuthService } from '../services/auth';
import { API_URL } from '../config/api.config';

// Se ejecuta alrededor de las peticiones realizadas con HttpClient.
export const authInterceptor: HttpInterceptorFn = (req, next) => {
  const auth = inject(AuthService);

  // Comprueba que la petición pertenece a nuestra API.
  const local = req.url.startsWith(`${API_URL}/`);

  // Identifica las rutas que pueden utilizarse sin token.
  const publicRequest =
    req.url.startsWith(`${API_URL}/publico/`) ||
    req.url === `${API_URL}/usuarios/login` ||
    req.url === `${API_URL}/usuarios/registro`;

  const token = auth.getToken();

  // Añade Authorization únicamente a las peticiones privadas de la API.
  const request =
    local && !publicRequest && token
      ? req.clone({
          setHeaders: {
            Authorization: `Bearer ${token}`,
          },
        })
      : req;

  // Envía la petición y atiende los errores de autenticación.
  return next(request).pipe(
    catchError((error: HttpErrorResponse) => {
      if (local && !publicRequest && error.status === 401) {
        auth.clearSession();
        auth.notice.set(
          'Tu sesión terminó. Inicia sesión nuevamente.',
        );
      }

      // Permite que el componente también reciba y muestre el error.
      return throwError(() => error);
    }),
  );
};