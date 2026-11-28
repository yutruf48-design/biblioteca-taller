import { Injectable, inject } from '@angular/core';
import { ApiService } from '../../core/services/api';

import {
  Devolucion,
  Page,
  Query,
} from '../../core/models/api.models';

@Injectable({ providedIn: 'root' })
export class DevolucionesService {
  private api = inject(ApiService);

  // Consulta devoluciones con búsqueda, filtros y paginación.
  list(query: Query): Promise<Page<Devolucion>> {
    return this.api.get('devoluciones', query);
  }

  // Obtiene la devolución y sus ejemplares.
  get(id: number): Promise<Devolucion> {
    return this.api.get(`devoluciones/${id}`);
  }

  // Envía los ejemplares recibidos; el backend genera la fecha de registro.
  create(
    codp: number,
    ejemplares: number[],
  ): Promise<Devolucion> {
    return this.api.post('devoluciones', {
      codp,
      ejemplares,
    });
  }

  // Solicita la anulación de una devolución existente.
  cancel(id: number): Promise<Devolucion> {
    return this.api.delete(`devoluciones/${id}`);
  }
}