//antigua forma de llamar la fechas y registrar
/*import { Component, inject, output } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { UiState } from '../../../core/services/ui-state';
import { ConfirmService } from '../../../shared/services/confirm';
import { ModalComponent } from '../../../shared/components/modal/modal';
import { FeedbackComponent } from '../../../shared/components/feedback/feedback';

import {
  RecordPickerComponent,
  PickRecord,
} from '../../../shared/components/record-picker/record-picker';

import { PrestamosService } from '../prestamos.service';

// Forma una fecha y hora local compatible con datetime-local.
function localDateTime(): string {
  const date = new Date();
  const local = new Date(
    date.getTime() - date.getTimezoneOffset() * 60000,
  );

  return local.toISOString().slice(0, 16);
}

// Conecta el formulario con las ventanas y selectores compartidos.
@Component({
  selector: 'app-prestamo-editor',
  standalone: true,
  imports: [
    FormsModule,
    ModalComponent,
    FeedbackComponent,
    RecordPickerComponent,
  ],
  templateUrl: './prestamo-editor.html',
})
export class PrestamoEditorComponent {
  saved = output<void>();
  closed = output<void>();

  private service = inject(PrestamosService);
  private confirm = inject(ConfirmService);

  ui = new UiState();

  // Propone inicialmente las fechas del equipo y un préstamo en sala.
  form = {
    fecha: localDateTime(),
    fini: localDateTime().slice(0, 10),
    ffin: localDateTime().slice(0, 10),
    tipopres: 'Sala',
  };

  person: {
    codper: number;
    nombre: string;
  } | null = null;

  copies: {
    codinv: number;
    titulo: string;
  }[] = [];

  picker: 'person' | 'copy' | null = null;

  // Conserva la persona elegida en el buscador.
  selectPerson(row: PickRecord): void {
    this.person = {
      codper: Number(row['codper']),
      nombre: String(row['nombre']),
    };

    this.picker = null;
  }

  // Añade el ejemplar seleccionado sin repetir su inventario.
  selectCopy(row: PickRecord): void {
    const id = Number(row['codinv']);

    if (!this.copies.some((copy) => copy.codinv === id)) {
      this.copies.push({
        codinv: id,
        titulo: String(row['titulo']),
      });
    }

    this.picker = null;
  }

  // Comprueba la selección y las fechas antes de registrar.
  async save(): Promise<void> {
    if (!this.person || !this.copies.length) {
      this.ui.error.set(
        'Selecciona un prestatario y al menos un ejemplar.',
      );
      return;
    }

    if (this.form.ffin < this.form.fini) {
      this.ui.error.set(
        'La fecha final no puede ser anterior a la inicial.',
      );
      return;
    }

    const accepted = await this.confirm.ask(
      '¿Registrar este préstamo con los ejemplares seleccionados?',
    );

    if (!accepted) return;

    // El operador no se envía: el servidor lo obtiene de la sesión.
    await this.ui.run(async () => {
      await this.service.create({
        ...this.form,
        fecha: this.form.fecha || null,
        codper: this.person!.codper,
        ejemplares: this.copies.map((copy) => copy.codinv),
      });

      this.saved.emit();
    });
  }
}*/
//nueva forma con la correccion realizada
import {
  Component,
  OnInit,
  inject,
  output,
} from '@angular/core';

import { FormsModule } from '@angular/forms';
import { RelojService } from '../../../core/services/reloj';
import { UiState } from '../../../core/services/ui-state';
import { ConfirmService } from '../../../shared/services/confirm';
import { ModalComponent } from '../../../shared/components/modal/modal';
import { FeedbackComponent } from '../../../shared/components/feedback/feedback';
import { FieldErrorComponent } from '../../../shared/components/field-error/field-error';


import {
  RecordPickerComponent,
  PickRecord,
} from '../../../shared/components/record-picker/record-picker';

import { PrestamosService } from '../prestamos.service';

@Component({
  selector: 'app-prestamo-editor',
  standalone: true,
  imports: [
    FormsModule,
    ModalComponent,
    FeedbackComponent,
    RecordPickerComponent,
    FieldErrorComponent,
  ],
  templateUrl: './prestamo-editor.html',
})
export class PrestamoEditorComponent implements OnInit {
  saved = output<void>();
  closed = output<void>();

  private service = inject(PrestamosService);
  private confirm = inject(ConfirmService);
  private reloj = inject(RelojService);

  ui = new UiState();
  ready = false;

  // Las fechas se completan cuando responde el backend.
  form = {
    fini: '',
    ffin: '',
    tipopres: 'Sala',
  };

  person: {
    codper: number;
    nombre: string;
  } | null = null;

  copies: {
    codinv: number;
    titulo: string;
  }[] = [];

  picker: 'person' | 'copy' | null = null;

  // Consulta la fecha del servidor al abrir el formulario.
  ngOnInit(): void {
    void this.cargarFecha();
  }

  // Obtiene las sugerencias de fechas sin usar el reloj del navegador.
  async cargarFecha(): Promise<void> {
    await this.ui.run(async () => {
      const hora = await this.reloj.actualizar();

      this.form.fini = hora.fecha;
      this.form.ffin = hora.fecha;
      this.ready = true;
    });
  }

  // Conserva la persona elegida en el buscador.
  selectPerson(row: PickRecord): void {
    this.person = {
      codper: Number(row['codper']),
      nombre: String(row['nombre']),
    };

    this.picker = null;
  }

  // Agrega el ejemplar sin repetir su inventario.
  selectCopy(row: PickRecord): void {
    const id = Number(row['codinv']);

    if (!this.copies.some((copy) => copy.codinv === id)) {
      this.copies.push({
        codinv: id,
        titulo: String(row['titulo']),
      });
    }

    this.picker = null;
  }

  // Comprueba los datos y confirma el registro.
  async save(): Promise<void> {
    if (this.ui.busy()) return;
    this.ui.clear();
    if (!this.ready || this.ui.busy()) return;

    if (!this.person || !this.copies.length) {
      this.ui.error.set(
        'Selecciona un prestatario y al menos un ejemplar.',
      );
      return;
    }

    if (this.form.ffin < this.form.fini) {
      this.ui.error.set(
        'La fecha final no puede ser anterior a la inicial.',
      );
      return;
    }

    const accepted = await this.confirm.ask(
      '¿Registrar este préstamo con los ejemplares seleccionados?',
    );

    if (!accepted) return;

    // El servidor genera la fecha de registro al guardar.
    await this.ui.run(async () => {
      await this.service.create({
        ...this.form,
        fecha: null,
        codper: this.person!.codper,
        ejemplares: this.copies.map((copy) => copy.codinv),
      });

      this.saved.emit();
    });
  }
}