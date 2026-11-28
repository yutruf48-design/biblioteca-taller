// Configuración general e inicialización de Angular.
import {
  ApplicationConfig,
  inject,
  provideAppInitializer,
  provideZoneChangeDetection,
} from '@angular/core';

import { provideRouter } from '@angular/router';
import {
  provideHttpClient,
  withInterceptors,
} from '@angular/common/http';

import { routes } from './app.routes';
import { authInterceptor } from './core/interceptors/auth-interceptor';
import { AuthService } from './core/services/auth';

// Registra las herramientas compartidas utilizadas por la aplicación.
export const appConfig: ApplicationConfig = {
  providers: [
    // Conserva la configuración de detección de cambios del proyecto.
    provideZoneChangeDetection({ eventCoalescing: true }),

    // Registra las rutas que ya existen.
    provideRouter(routes),

    // Registra HttpClient con nuestro interceptor.
    provideHttpClient(withInterceptors([authInterceptor])),

    // Intenta recuperar la sesión antes de completar el arranque.
    provideAppInitializer(() => inject(AuthService).restore()),
  ],
};