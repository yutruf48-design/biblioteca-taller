import { Injectable, inject, signal } from '@angular/core';
import { ApiService } from './api';
import { errorMessage } from './ui-state';

// Describe la información recibida del reloj del backend.
export interface HoraServidor {
  fecha: string;
  fechaHora: string;
  zona: string;
  //se lo quito
  // saludo: string;
}

@Injectable({ providedIn: 'root' })
export class RelojService {
  private api = inject(ApiService);
  private pendiente?: Promise<HoraServidor>;

  datos = signal<HoraServidor | null>(null);
  error = signal('');

  // Comparte la petición cuando varias consultas coinciden.
  actualizar(): Promise<HoraServidor> {
    if (this.pendiente) {
      return this.pendiente;
    }

    this.error.set('');

    this.pendiente = this.api
      .get<HoraServidor>('publico/reloj')
      .then((datos) => {
        this.datos.set(datos);
        return datos;
      })
      .catch((error: unknown) => {
        // No sustituye un fallo del servidor por la hora del equipo.
        this.datos.set(null);
        this.error.set(errorMessage(error));
        throw error;
      })
      .finally(() => {
        this.pendiente = undefined;
      });

    return this.pendiente;
  }
}