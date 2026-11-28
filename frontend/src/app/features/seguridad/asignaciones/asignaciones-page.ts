import { Component, DestroyRef, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';

import {
  CatalogRow,
  emptyPage,
} from '../../../core/models/api.models';

import { UiState } from '../../../core/services/ui-state';
import { AuthService } from '../../../core/services/auth';
import { ConfirmService } from '../../../shared/services/confirm';

import {
  FeedbackComponent,
} from '../../../shared/components/feedback/feedback';

import {
  PaginatorComponent,
} from '../../../shared/components/paginator/paginator';

import {
  ASSIGNMENTS,
  AssignmentConfig,
} from './asignacion.config';

import {
  AsignacionesService,
  ParentRow,
} from './asignaciones.service';

// Conecta la pantalla con su plantilla y los componentes compartidos.
@Component({
  selector: 'app-asignaciones-page',
  standalone: true,
  imports: [
    FormsModule,
    FeedbackComponent,
    PaginatorComponent,
  ],
  templateUrl: './asignaciones-page.html',
})
export class AsignacionesPageComponent {
  private service = inject(AsignacionesService);
  private route = inject(ActivatedRoute);
  private auth = inject(AuthService);
  private confirm = inject(ConfirmService);
  private destroyRef = inject(DestroyRef);

  // Mantiene separados los estados de carga y guardado.
  config: AssignmentConfig = ASSIGNMENTS['procesos'];
  ui = new UiState();
  childUi = new UiState();
  saveUi = new UiState();

  parents = emptyPage<ParentRow>(10);
  children = emptyPage<CatalogRow>(10);

  parent: ParentRow | null = null;
  parentQ = '';
  childQ = '';
  assigned = '';

  private ticket = 0;

  // Reinicia los datos cuando cambia el tipo de asignación de la ruta.
  constructor() {
    this.route.data
      .pipe(takeUntilDestroyed())
      .subscribe((data) => {
        this.config = ASSIGNMENTS[data['assignment'] as string];

        this.parent = null;
        this.children = emptyPage(10);

        this.parentQ = '';
        this.childQ = '';
        this.assigned = '';

        this.ui = new UiState();
        this.childUi = new UiState();
        this.saveUi = new UiState();

        this.ticket++;
        void this.loadParents();
      });
  }

  // Obtiene el identificador del usuario, rol o menú seleccionado.
  parentId(row: ParentRow): string | number {
    return row[this.config.parentKey]!;
  }

  // Obtiene el identificador de la opción relacionada.
  childId(row: CatalogRow): number {
    return row[this.config.childKey]!;
  }

  // Consulta la lista principal con búsqueda y paginación.
  async loadParents(pagina = 0): Promise<void> {
    const config = this.config;

    await this.ui.run(async () => {
      const response = await this.service.parents(config, {
        q: this.parentQ,
        pagina,
        tamano: 10,
      });

      if (config === this.config) {
        this.parents = response;
      }
    });
  }

  // Selecciona un registro y consulta sus opciones.
  async select(row: ParentRow): Promise<void> {
    this.parent = row;
    this.childQ = '';
    this.assigned = '';

    this.ticket++;
    await this.loadChildren();
  }

  // Descarta respuestas antiguas para no mezclar listas de opciones.
  async loadChildren(pagina = 0): Promise<void> {
    if (!this.parent) return;

    const ticket = ++this.ticket;
    const id = this.parentId(this.parent);
    const config = this.config;

    this.childUi = new UiState();

    await this.childUi.run(async () => {
      const response = await this.service.children(config, id, {
        q: this.childQ,
        asignado: this.assigned,
        pagina,
        tamano: 10,
      });

      if (ticket === this.ticket) {
        this.children = response;
      }
    });
  }

  // Solicita confirmación antes de retirar una asignación.
  async toggle(row: CatalogRow, event: Event): Promise<void> {
    const checkbox = event.target as HTMLInputElement;
    const assigned = checkbox.checked;

    // Conserva la casilla hasta confirmar y recibir respuesta del backend.
    checkbox.checked = !!row.asignado;

    if (
      !this.parent ||
      this.saveUi.busy() ||
      this.childUi.busy() ||
      this.confirm.message() ||
      assigned === !!row.asignado
    ) {
      return;
    }

    const selectedParent = this.parent;
    const parent = this.parentId(selectedParent);
    const config = this.config;
    const child = this.childId(row);

    // Cancelar o cerrar la ventana termina aquí, sin enviar la petición.
    if (!assigned) {
      const label = selectedParent.login
        ? `${selectedParent.nombre} (${selectedParent.login})`
        : selectedParent.nombre;

      const accepted = await this.confirm.ask(
        `¿Estás seguro de quitar «${row.nombre}» de «${label}»? ` +
        'Esta acción puede retirar acceso a funciones del sistema, ' +
        'incluso a tu propia cuenta.',
      );

      if (!accepted) {
        return;
      }
    }

    // Evita ejecutar una confirmación de una pantalla o selección anterior.
    if (
      this.destroyRef.destroyed ||
      this.config !== config ||
      this.parent !== selectedParent
    ) {
      return;
    }

    // Guarda el cambio y vuelve a consultar las asignaciones.
    await this.saveUi.run(async () => {
      await this.service.set(config, parent, child, assigned);

      row.asignado = assigned;

      this.children = await this.service.children(config, parent, {
        q: this.childQ,
        asignado: this.assigned,
        pagina: this.children.pagina,
        tamano: 10,
      });

      await this.auth.refresh();
    }, 'Asignación guardada.');
  }
}