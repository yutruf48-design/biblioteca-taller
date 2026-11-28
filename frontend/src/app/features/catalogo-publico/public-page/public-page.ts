import { Component, OnInit, inject } from '@angular/core';
import { DatePipe } from '@angular/common';

import {
  Query,
  Texto,
  emptyPage,
  fullName,
} from '../../../core/models/api.models';

import { UiState } from '../../../core/services/ui-state';
import { FeedbackComponent } from '../../../shared/components/feedback/feedback';
import { PaginatorComponent } from '../../../shared/components/paginator/paginator';
import { TextFiltersComponent } from '../../textos/text-filters/text-filters';
import { TextosService } from '../../textos/textos.service';
import { PdfViewerComponent } from '../pdf-viewer/pdf-viewer';

// Reutiliza los filtros y conecta los resultados con el visor de documentos.
@Component({
  selector: 'app-public-page',
  standalone: true,
  imports: [
    DatePipe,
    FeedbackComponent,
    PaginatorComponent,
    TextFiltersComponent,
    PdfViewerComponent,
  ],
  templateUrl: './public-page.html',
})
export class PublicPageComponent implements OnInit {
  private service = inject(TextosService);

  ui = new UiState();
  data = emptyPage<Texto>();
  query: Query = {};

  document: {
    path: string;
    title: string;
  } | null = null;

  // Consulta la primera página al entrar al catálogo.
  ngOnInit(): void {
    void this.load();
  }

  // Forma una descripción con los nombres de los autores.
  authors(text: Texto): string {
    return text.autores.map(fullName).join(', ');
  }

  // Aplica una búsqueda nueva desde la primera página.
  search(query: Query): void {
    this.query = query;
    void this.load();
  }

  // Consulta el endpoint público conservando los filtros actuales.
  async load(pagina = 0): Promise<void> {
    await this.ui.run(async () => {
      this.data = await this.service.list(
        {
          ...this.query,
          pagina,
          tamano: 15,
        },
        true,
      );
    });
  }

  // Prepara el documento del texto y tipo elegidos.
  view(text: Texto, tipo: number): void {
    this.document = {
      path: `publico/textos/${text.codt}/documentos/${tipo}`,
      title: text.titulo,
    };
  }
}
