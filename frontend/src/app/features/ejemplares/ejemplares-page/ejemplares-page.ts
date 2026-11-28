import { Component, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';

import {
  Ejemplar,
  emptyPage,
} from '../../../core/models/api.models';

import { UiState } from '../../../core/services/ui-state';
import { ConfirmService } from '../../../shared/services/confirm';
import { FeedbackComponent } from '../../../shared/components/feedback/feedback';
import { PaginatorComponent } from '../../../shared/components/paginator/paginator';
import { ModalComponent } from '../../../shared/components/modal/modal';
import { FieldErrorComponent } from '../../../shared/components/field-error/field-error';

import {
  RecordPickerComponent,
  PickRecord,
} from '../../../shared/components/record-picker/record-picker';

import { EjemplaresService } from '../ejemplares.service';

// Reutiliza el selector, las ventanas y los mensajes del proyecto.
@Component({
  selector: 'app-ejemplares-page',
  standalone: true,
  imports: [
    FormsModule,
    FeedbackComponent,
    PaginatorComponent,
    ModalComponent,
    RecordPickerComponent,
    FieldErrorComponent,
  ],
  templateUrl: './ejemplares-page.html',
})
export class EjemplaresPageComponent {
  private service = inject(EjemplaresService);
  private confirm = inject(ConfirmService);

  // Separa el estado del listado del estado del formulario.
  ui = new UiState();
  editorUi = new UiState();

  data = emptyPage<Ejemplar>(10);
  q = '';
  estado = '1';

  text: {
    codt: number;
    titulo: string;
  } | null = null;

  picker = false;
  editing = false;

  oldId?: number;
  inventory: number | null = null;

  // Conserva el texto elegido y consulta sus ejemplares.
  select(row: PickRecord): void {
    this.text = {
      codt: Number(row['codt']),
      titulo: String(row['titulo']),
    };

    this.picker = false;
    void this.load();
  }

  // Consulta una página de ejemplares del texto seleccionado.
  async load(pagina = 0): Promise<void> {
    if (!this.text) return;

    await this.ui.run(async () => {
      this.data = await this.service.list({
        codt: this.text!.codt,
        estado: this.estado,
        q: this.q,
        pagina,
        tamano: 10,
      });
    });
  }

  // Abre el formulario vacío o con el inventario del ejemplar elegido.
  edit(row?: Ejemplar): void {
    this.oldId = row?.codinv;
    this.inventory = row?.codinv || null;

    this.editorUi = new UiState();
    this.editing = true;
  }

  // Valida el inventario y pide confirmación antes de guardarlo.
  async save(): Promise<void> {
    if (this.editorUi.busy()) return;
    this.editorUi.clear();
    if (
      !Number.isInteger(this.inventory) ||
      !this.inventory ||
      this.inventory < 1
    ) {
      this.editorUi.error.set(
        'El inventario debe ser un entero positivo.',
      );
      return;
    }

    const accepted = await this.confirm.ask(
      '¿Guardar el número de inventario?',
    );

    if (!accepted) return;

    // Decide si corresponde crear un ejemplar o renumerar uno existente.
    await this.editorUi.run(async () => {
      if (this.oldId) {
        await this.service.renumber(
          this.oldId,
          this.inventory!,
        );
      } else {
        await this.service.create(
          this.text!.codt,
          this.inventory!,
        );
      }

      this.editing = false;
      await this.load();
    });
  }

  // Confirma la baja o habilitación y actualiza el listado.
  async state(row: Ejemplar): Promise<void> {
    const accepted = await this.confirm.ask(
      `¿${row.estado === 1 ? 'Dar de baja' : 'Habilitar'} ` +
      `el ejemplar ${row.codinv}?`,
    );

    if (!accepted) return;

    await this.ui.run(async () => {
      await this.service.state(
        row.codinv,
        row.estado !== 1,
      );

      this.data = await this.service.list({
        codt: this.text!.codt,
        estado: this.estado,
        q: this.q,
        pagina: 0,
        tamano: 10,
      });
    }, 'Estado actualizado.');
  }
}