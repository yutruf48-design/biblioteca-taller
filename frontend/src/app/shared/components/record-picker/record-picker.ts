import {
  Component,
  OnInit,
  inject,
  input,
  output,
} from '@angular/core';

import { FormsModule } from '@angular/forms';
import { ApiService } from '../../../core/services/api';

import {
  Page,
  Query,
  emptyPage,
} from '../../../core/models/api.models';

import { UiState } from '../../../core/services/ui-state';
import { ModalComponent } from '../modal/modal';
import { FeedbackComponent } from '../feedback/feedback';
import { PaginatorComponent } from '../paginator/paginator';

// Permite recibir registros de diferentes catálogos.
export interface PickRecord {
  [key: string]: unknown;
}

// Reutiliza la ventana, los mensajes y la paginación existentes.
@Component({
  selector: 'app-record-picker',
  standalone: true,
  imports: [
    FormsModule,
    ModalComponent,
    FeedbackComponent,
    PaginatorComponent,
  ],
  templateUrl: './record-picker.html',
})
export class RecordPickerComponent implements OnInit {
  // El componente que abre el selector proporciona su configuración.
  title = input.required<string>();
  endpoint = input.required<string>();
  query = input<Query>({});
  idKey = input.required<string>();
  labelKey = input('nombre');

  // Comunica al componente principal la selección o el cierre.
  selected = output<PickRecord>();
  closed = output<void>();

  api = inject(ApiService);
  ui = new UiState();

  q = '';
  data: Page<PickRecord> = emptyPage(10);

  // Consulta la primera página al abrir la ventana.
  ngOnInit(): void {
    void this.load();
  }

  // Combina los filtros recibidos con la búsqueda y la página solicitada.
  async load(pagina = 0): Promise<void> {
    await this.ui.run(async () => {
      this.data = await this.api.get(this.endpoint(), {
        ...this.query(),
        q: this.q,
        pagina,
        tamano: 10,
      });
    });
  }

  // Forma la descripción e incluye apellidos cuando existen.
  label(row: PickRecord): string {
    return [
      row[this.labelKey()],
      row['ap'],
      row['am'],
    ]
      .filter(Boolean)
      .join(' ');
  }
}