import {
  Component,
  OnInit,
  inject,
  input,
  output,
} from '@angular/core';

import { FormsModule } from '@angular/forms';

import {
  CatalogRow,
  Query,
} from '../../../core/models/api.models';

import { UiState } from '../../../core/services/ui-state';

import {
  FeedbackComponent,
} from '../../../shared/components/feedback/feedback';

import { TextosService } from '../textos.service';

// Presenta los filtros y comunica la búsqueda a la pantalla principal.
@Component({
  selector: 'app-text-filters',
  standalone: true,
  imports: [
    FormsModule,
    FeedbackComponent,
  ],
  templateUrl: './text-filters.html',
})
export class TextFiltersComponent implements OnInit {
  // Ajusta los filtros al modo público o administrativo.
  publico = input(false);
  busy = input(false);
  search = output<Query>();

  private service = inject(TextosService);
  ui = new UiState();

  areas: CatalogRow[] = [];
  editoriales: CatalogRow[] = [];
  tipos: CatalogRow[] = [];

  q = '';
  autor = '';
  coda = '';
  code = '';
  codtipo = '';
  estado = '1';

  // Carga las opciones cuando aparece el componente.
  ngOnInit(): void {
    void this.load();
  }

  // Consulta los tres catálogos en paralelo.
  async load(): Promise<void> {
    await this.ui.run(async () => {
      [this.areas, this.editoriales, this.tipos] =
        await Promise.all(
          ['areas', 'editoriales', 'tipos'].map(
            (name) => this.service.options(name, this.publico()),
          ),
        );
    });
  }

  // Entrega los filtros actuales a quien muestra el listado de textos.
  submit(): void {
    this.search.emit({
      q: this.q,
      autor: this.autor,
      coda: this.coda,
      code: this.code,
      codtipo: this.codtipo,
      ...(this.publico() ? {} : { estado: this.estado }),
    });
  }
}
