import { Injectable, inject } from '@angular/core';
import { ApiService } from '../../core/services/api';

import {
  Page,
  Query,
  Ejemplar,
} from '../../core/models/api.models';

@Injectable({ providedIn: 'root' })
export class EjemplaresService {
  private api = inject(ApiService);

  // Consulta ejemplares con los filtros y la paginación recibidos.
  list(query: Query): Promise<Page<Ejemplar>> {
    return this.api.get('ejemplares', query);
  }

  // Registra una copia física asociada al texto seleccionado.
  create(codt: number, codinv: number): Promise<Ejemplar> {
    return this.api.post('ejemplares', {
      codt,
      codinv,
    });
  }

  // Envía el inventario anterior en la URL y el nuevo en el cuerpo.
  renumber(id: number, codinv: number): Promise<Ejemplar> {
    return this.api.put(`ejemplares/${id}/inventario`, {
      codinv,
    });
  }

  // Habilita o da de baja el ejemplar conservando su historial.
  state(id: number, active: boolean): Promise<Ejemplar> {
    return active
      ? this.api.put(`ejemplares/${id}/habilitar`)
      : this.api.delete(`ejemplares/${id}`);
  }
}