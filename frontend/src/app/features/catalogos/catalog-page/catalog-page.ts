// Herramientas de componentes, formularios y rutas.
import { Component, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';

// Modelos y utilidades compartidas.
import {
  CatalogRow,
  emptyPage,
  fullName,
} from '../../../core/models/api.models';
import { UiState } from '../../../core/services/ui-state';
import { ConfirmService } from '../../../shared/services/confirm';

// Componentes reutilizados por el listado.
import { FeedbackComponent } from '../../../shared/components/feedback/feedback';
import { PaginatorComponent } from '../../../shared/components/paginator/paginator';
import { ReportViewerComponent } from '../../../shared/components/report-viewer/report-viewer';
import { CatalogEditorComponent } from '../catalog-editor/catalog-editor';

// Configuración y servicio de esta funcionalidad.
import {
  CATALOGS,
  CatalogConfig,
  CatalogName,
} from '../catalog.config';
import { CatalogService } from '../catalog.service';

// Registra los componentes que utiliza la plantilla.
@Component({
  selector: 'app-catalog-page',
  standalone: true,
  imports: [
    FormsModule,
    FeedbackComponent,
    PaginatorComponent,
    CatalogEditorComponent,
    ReportViewerComponent,
  ],
  templateUrl: './catalog-page.html',
})
export class CatalogPageComponent {
  private route = inject(ActivatedRoute);
  private service = inject(CatalogService);
  private confirm = inject(ConfirmService);

  // Estado inicial del listado y sus filtros.
  config: CatalogConfig = CATALOGS.areas;
  ui = new UiState();
  data = emptyPage<CatalogRow>(10);
  q = '';
  estado = '1';

  // Controla el editor y el reporte que están abiertos.
  editing = false;
  record: CatalogRow | null = null;
  report = '';

  // Reutiliza la función que une nombre y apellidos.
  name = fullName;

  // Lee la configuración de la ruta y carga el catálogo correspondiente.
  constructor() {
    this.route.data
      .pipe(takeUntilDestroyed())
      .subscribe((data) => {
        this.config = CATALOGS[data['catalog'] as CatalogName];

        this.q = '';
        this.estado = '1';
        this.editing = false;
        this.report = '';
        this.ui = new UiState();

        void this.load();
      });
  }

  // Obtiene el código del registro según el catálogo actual.
  id(row: CatalogRow): number {
    return row[this.config.key]!;
  }

  // Consulta una página utilizando los filtros actuales.
  async load(pagina = 0): Promise<void> {
    const config = this.config;

    await this.ui.run(async () => {
      const data = await this.service.list(config.endpoint, {
        q: this.q,
        estado: this.estado,
        pagina,
        tamano: config.size,
      });

      // Evita colocar una respuesta si ya se cambió a otro catálogo.
      if (this.config === config) {
        this.data = data;
      }
    });
  }

  // Abre el editor con un registro o vacío para crear uno nuevo.
  edit(row: CatalogRow | null): void {
    this.record = row;
    this.editing = true;
  }

  // Cierra el editor y consulta otra vez la página actual.
  async saved(): Promise<void> {
    this.editing = false;
    await this.load(this.data.pagina);
    this.ui.success.set('Datos guardados.');
  }

  // Solicita confirmación antes de cambiar el estado del registro.
  async state(row: CatalogRow): Promise<void> {
    const active = row.estado !== 1;

    const accepted = await this.confirm.ask(
      `¿${active ? 'Habilitar' : 'Dar de baja'} «${this.name(row)}»?`,
    );

    if (!accepted) return;

    await this.ui.run(async () => {
      await this.service.state(
        this.config.endpoint,
        this.id(row),
        active,
      );

      // Vuelve a la primera página después del cambio de estado.
      this.data = await this.service.list(
        this.config.endpoint,
        {
          q: this.q,
          estado: this.estado,
          pagina: 0,
          tamano: this.config.size,
        },
      );
    }, 'Estado actualizado.');
  }
}