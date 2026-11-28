import { Component, OnInit, inject } from '@angular/core';
import { DatePipe } from '@angular/common';

import {
  Texto,
  Query,
  emptyPage,
  fullName,
} from '../../../core/models/api.models';

import { UiState } from '../../../core/services/ui-state';
import { ConfirmService } from '../../../shared/services/confirm';
import { FeedbackComponent } from '../../../shared/components/feedback/feedback';
import { PaginatorComponent } from '../../../shared/components/paginator/paginator';
import { ReportViewerComponent } from '../../../shared/components/report-viewer/report-viewer';
import { TextFiltersComponent } from '../text-filters/text-filters';
import { TextoEditorComponent } from '../texto-editor/texto-editor';
import { TextosService } from '../textos.service';

// Compone la pantalla con filtros, formulario, tabla y reportes.
@Component({
  selector: 'app-textos-page',
  standalone: true,
  imports: [
    DatePipe,
    FeedbackComponent,
    PaginatorComponent,
    ReportViewerComponent,
    TextFiltersComponent,
    TextoEditorComponent,
  ],
  templateUrl: './textos-page.html',
})
export class TextosPageComponent implements OnInit {
  private service = inject(TextosService);
  private confirm = inject(ConfirmService);

  ui = new UiState();
  data = emptyPage<Texto>();
  query: Query = { estado: 1 };

  editing = false;
  id?: number;
  report = '';

  // Muestra inicialmente los textos activos.
  ngOnInit(): void {
    void this.load();
  }

  // Convierte la lista de autores en un texto legible para la tabla.
  authors(text: Texto): string {
    return text.autores.map(fullName).join(', ');
  }

  // Aplica los filtros y comienza nuevamente en la primera página.
  search(query: Query): void {
    this.query = query;
    void this.load();
  }

  // Solicita una página conservando los filtros actuales.
  async load(pagina = 0): Promise<void> {
    await this.ui.run(async () => {
      this.data = await this.service.list({
        ...this.query,
        pagina,
        tamano: 15,
      });
    });
  }

  // Abre el formulario vacío o con el identificador del texto elegido.
  edit(text?: Texto): void {
    this.id = text?.codt;
    this.editing = true;
  }

  // Cierra el editor y actualiza el listado después del guardado.
  async saved(): Promise<void> {
    this.editing = false;

    await this.load(this.data.pagina);
    this.ui.success.set('Texto guardado.');
  }

  // Confirma la baja o habilitación antes de modificar el registro.
  async state(text: Texto): Promise<void> {
    const accepted = await this.confirm.ask(
      `¿${text.estado === 1 ? 'Dar de baja' : 'Habilitar'} ` +
      `«${text.titulo}»?`,
    );

    if (!accepted) {
      return;
    }

    await this.ui.run(async () => {
      await this.service.state(
        text.codt,
        text.estado !== 1,
      );

      this.data = await this.service.list({
        ...this.query,
        pagina: 0,
        tamano: 15,
      });
    }, 'Estado actualizado.');
  }
}
