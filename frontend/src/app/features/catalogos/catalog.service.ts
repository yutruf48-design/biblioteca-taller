// Herramientas para registrar el servicio y obtener sus dependencias.
import { Injectable, inject } from '@angular/core';

import { ApiService } from '../../core/services/api';
import {
  CatalogRow,
  Page,
  Query,
} from '../../core/models/api.models';

// Comparte las operaciones HTTP utilizadas por los catálogos.
@Injectable({ providedIn: 'root' })
export class CatalogService {
  private api = inject(ApiService);

  // Consulta una página de registros utilizando los filtros recibidos.
  list(
    name: string,
    query: Query,
  ): Promise<Page<CatalogRow>> {
    return this.api.get(name, query);
  }

  // Si existe un código, modifica el registro.
  // Si no existe, solicita crear uno nuevo.
  save(
    name: string,
    id: number | undefined,
    body: object,
  ): Promise<CatalogRow> {
    return id
      ? this.api.put(`${name}/${id}`, body)
      : this.api.post(name, body);
  }

  // Solicita habilitar o dar de baja un registro.
  state(
    name: string,
    id: number,
    active: boolean,
  ): Promise<CatalogRow> {
    return active
      ? this.api.put(`${name}/${id}/habilitar`)
      : this.api.delete(`${name}/${id}`);
  }
}