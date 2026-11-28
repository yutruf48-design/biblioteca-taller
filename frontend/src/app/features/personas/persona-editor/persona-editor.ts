// Herramientas para definir el componente y sus entradas y eventos.
import {
  Component,
  OnInit,
  inject,
  input,
  output,
} from '@angular/core';
import { FormsModule } from '@angular/forms';

import { PERSON_TYPES } from '../../../core/config/api.config';
import { UiState, errorMessage, } from '../../../core/services/ui-state';
import { ConfirmService } from '../../../shared/services/confirm';
import { ModalComponent } from '../../../shared/components/modal/modal';
import { FeedbackComponent } from '../../../shared/components/feedback/feedback';
import { FieldErrorComponent } from '../../../shared/components/field-error/field-error';

import {
  PersonasService,
  PersonaInput,
} from '../personas.service';

// Registra los componentes utilizados por el formulario.
@Component({
  selector: 'app-persona-editor',
  standalone: true,
  imports: [
    FormsModule,
    ModalComponent,
    FeedbackComponent,
    FieldErrorComponent,
  ],
  templateUrl: './persona-editor.html',
})
export class PersonaEditorComponent implements OnInit {
  // Si existe id, se modificará esa persona.
  id = input<number>();

  saved = output<string>();
  closed = output<void>();

  private service = inject(PersonasService);
  private confirm = inject(ConfirmService);

  ui = new UiState();
  types = PERSON_TYPES;

  // Conserva el código después de guardar los datos personales.
  savedId?: number;

  // Guarda temporalmente el archivo seleccionado.
  photo?: File;

  // Valores iniciales para una persona nueva.
  form: PersonaInput = {
    nombre: '',
    ap: '',
    am: '',
    genero: 'M',
    tipoper: PERSON_TYPES[1].value,
    ci: '',
    telefonos: [],
  };

  // Al editar, consulta y copia los datos completos de la persona.
  ngOnInit(): void {
    this.savedId = this.id();

    if (this.id()) {
      void this.ui.run(async () => {
        const p = await this.service.get(this.id()!);

        this.form = {
          nombre: p.nombre,
          ap: p.ap || '',
          am: p.am || '',
          genero: p.genero,
          tipoper: p.tipoper,
          ci: String(p.ci || ''),
          telefonos: [...(p.telefonos || [])],
        };
      });
    }
  }

  // Conserva el archivo sin subirlo todavía.
  selectPhoto(event: Event): void {
    this.photo =
      (event.target as HTMLInputElement).files?.[0];
  }
  ///apellido y nombre
  get tieneApellido(): boolean {
    return Boolean(this.form.ap?.trim() || this.form.am?.trim());
  }
  // Valida y guarda los datos; después sube la foto si existe.
  async save(): Promise<void> {
    if (this.ui.busy()) return;
    this.ui.clear();
    //mensaje de error si no hay apellido
    if (!this.tieneApellido) {
      this.ui.error.set('Ingresa al menos un apellido (paterno o materno).');
      return;
    }
    if (!this.form.nombre.trim()) {
      this.ui.error.set('Escribe el nombre de la persona.');
      return;
    }

    // Set permite detectar teléfonos repetidos.
    if (
      new Set(
        this.form.telefonos.map((t) => t.trim()),
      ).size !== this.form.telefonos.length
    ) {
      this.ui.error.set('No repitas números de teléfono.');
      return;
    }

    // Comprueba el archivo antes de enviar los datos.
    if (
      this.photo &&
      (
        !['image/jpeg', 'image/png'].includes(this.photo.type) ||
        this.photo.size > 20 * 1024 * 1024
      )
    ) {
      this.ui.error.set(
        'Selecciona una foto JPG o PNG de hasta 20 MB.',
      );
      return;
    }

    if (
      !(await this.confirm.ask(
        '¿Guardar los datos de esta persona?',
      ))
    ) {
      return;
    }

    await this.ui.run(async () => {
      // Guarda los campos y elimina espacios externos de nombre y teléfonos.
      const p = await this.service.save(this.savedId, {
        ...this.form,
        nombre: this.form.nombre.trim(),
        telefonos: this.form.telefonos.map((t) => t.trim()),
      });

      // Si falla la foto, el siguiente intento modifica la persona ya creada.
      this.savedId = p.codper;

      if (this.photo) {
        try {
          await this.service.photo(p.codper, this.photo);
        } catch (error) {
            const message = errorMessage(error);

            this.ui.fieldErrors.set({
              foto: message,
            });

            throw new Error(
              'Los datos personales se guardaron, pero falló la foto. '
              + message
              + ' Puedes reintentar Guardar o quitar el archivo.',
            );
          }
      }

      this.saved.emit(p.mensaje);
    });
  }
}