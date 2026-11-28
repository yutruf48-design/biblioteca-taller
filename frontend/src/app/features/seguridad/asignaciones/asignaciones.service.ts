import { Injectable, inject } from '@angular/core';
import { ApiService } from '../../../core/services/api';
import { CatalogRow, Page, Query } from '../../../core/models/api.models';
import { AssignmentConfig } from './asignacion.config';

// Representa un usuario, rol o menú de la lista principal.
export interface ParentRow {
  nombre: string;
  estado: number;
  codm?: number;
  codr?: number;
  login?: string;
}

@Injectable({ providedIn: 'root' })
export class AsignacionesService {
  private api = inject(ApiService);

  // Obtiene los registros a los que se asignarán opciones.
  parents(
    config: AssignmentConfig,
    query: Query,
  ): Promise<Page<ParentRow>> {
    return this.api.get(config.parentEndpoint, query);
  }

  // Construye la dirección según la relación y el registro elegido.
  private path(
    config: AssignmentConfig,
    id: string | number,
  ): string {
    return (
      `asignaciones/${config.parentPath}/` +
      `${encodeURIComponent(id)}/${config.childPath}`
    );
  }

  // Obtiene las opciones e indica cuáles ya están asignadas.
  children(
    config: AssignmentConfig,
    id: string | number,
    query: Query,
  ): Promise<Page<CatalogRow>> {
    return this.api.get(this.path(config, id), query);
  }

  // Agrega o retira la relación entre los dos registros.
  set(
    config: AssignmentConfig,
    parent: string | number,
    child: number,
    assigned: boolean,
  ): Promise<unknown> {
    const path = `${this.path(config, parent)}/${child}`;

    return assigned
      ? this.api.put(path)
      : this.api.delete(path);
  }
}