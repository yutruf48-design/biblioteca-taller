import { Injectable, inject } from '@angular/core';
import { ApiService } from '../../core/services/api';
import { Page, Prestamo, Query } from '../../core/models/api.models';

// Define los datos necesarios para registrar un préstamo.
export interface PrestamoInput {
  fecha: string | null;
  fini: string;
  ffin: string;
  tipopres: string;
  codper: number;
  ejemplares: number[];
}

@Injectable({ providedIn: 'root' })
export class PrestamosService {
  private api = inject(ApiService);

  // Consulta la gestión general o los préstamos del usuario conectado.
  list(query: Query, own = false): Promise<Page<Prestamo>> {
    return this.api.get(
      own ? 'prestamos/mis-prestamos' : 'prestamos',
      query,
    );
  }

  // Obtiene la cabecera y los ejemplares de un préstamo.
  get(id: number, own = false): Promise<Prestamo> {
    return this.api.get(
      own
        ? `prestamos/mis-prestamos/${id}`
        : `prestamos/${id}`,
    );
  }

  // Registra el préstamo con la persona y los inventarios seleccionados.
  create(body: PrestamoInput): Promise<Prestamo> {
    return this.api.post('prestamos', body);
  }

  // Solicita la anulación; el componente pide confirmación previamente.
  cancel(id: number): Promise<Prestamo> {
    return this.api.delete(`prestamos/${id}`);
  }

  // Busca coincidencias de inventario entre los préstamos consultados.
  // El backend actual no ofrece ese filtro directamente.
  async byInventory(
    query: Query,
    inventory: number,
  ): Promise<Prestamo[]> {
    const loans = await this.api.options<Prestamo>(
      'prestamos',
      query,
    );

    const found: Prestamo[] = [];

    // Consulta los detalles en grupos de cinco peticiones simultáneas.
    for (let i = 0; i < loans.length; i += 5) {
      const group = await Promise.all(
        loans
          .slice(i, i + 5)
          .map((loan) => this.get(loan.codp)),
      );

      found.push(
        ...group.filter(
          (loan) => loan.detalles?.some(
            (detail) => detail.codinv === inventory,
          ),
        ),
      );
    }

    return found;
  }
}