// Herramientas del componente y sus entradas y eventos.
import {
  Component,
  OnInit,
  inject,
  input,
  output,
} from '@angular/core';
import { FormsModule } from '@angular/forms';

import { CatalogRow } from '../../../core/models/api.models';
import { UiState } from '../../../core/services/ui-state';
import { ConfirmService } from '../../../shared/services/confirm';
import { ModalComponent } from '../../../shared/components/modal/modal';
import { FeedbackComponent } from '../../../shared/components/feedback/feedback';
import { CatalogConfig } from '../catalog.config';
import { CatalogService } from '../catalog.service';
import { FieldErrorComponent } from '../../../shared/components/field-error/field-error';

// Registra las herramientas utilizadas por el formulario.
@Component({
  selector: 'app-catalog-editor',
  standalone: true,
  imports: [
    FormsModule,
    ModalComponent,
    FeedbackComponent,
    FieldErrorComponent,
  ],
  templateUrl: './catalog-editor.html',
})
export class CatalogEditorComponent implements OnInit {
  // Recibe el catálogo y el registro que se desea modificar.
  // Un registro null significa que se creará uno nuevo.
  config = input.required<CatalogConfig>();
  record = input<CatalogRow | null>(null);

  // Comunica al listado que se guardó o que se cerró el formulario.
  saved = output<void>();
  closed = output<void>();

  ui = new UiState();

  private service = inject(CatalogService);
  private confirm = inject(ConfirmService);

  // Mantiene una copia editable de los campos del formulario.
  form = {
    nombre: '',
    ////////1
    //nivel: 0,
    ap: '',
    am: '',
    genero: 'M',
    sw: 0,
  };

  // Al editar, copia los datos recibidos a los controles.
  ngOnInit(): void {
    const r = this.record();

    if (r) {
      this.form = {
        nombre: r.nombre,
        ///////2
        //nivel: r.nivel ?? 0,
        ap: r.ap || '',
        am: r.am || '',
        genero: r.genero || 'M',
        sw: r.sw || 0,
      };
    }
  }

  // Valida, pide confirmación y envía los campos del catálogo actual.
  async save(): Promise<void> {
    if (this.ui.busy()) return;
    this.ui.clear();
    if (!this.form.nombre.trim()) {
      this.ui.error.set('Escribe un nombre.');
      return;
    }
    //validacion para un apellido almenos
    if (
      this.config().endpoint === 'autores' &&
      !this.form.ap.trim() &&
      !this.form.am.trim()
    ) {
      this.ui.error.set('Ingresa al menos un apellido: paterno o materno.');
      return;
    }
    ////3
    //validacion del nivel 
    /*if (
      this.config().endpoint === 'editoriales' &&
      (
        !Number.isInteger(this.form.nivel) ||
        this.form.nivel < -2147483648 ||
        this.form.nivel > 2147483647
      )
    ) {
      this.ui.error.set('Escribe un nivel entero válido, sin decimales.');
      return;
    }*/

    const accepted = await this.confirm.ask(
      `¿${this.record() ? 'Modificar' : 'Guardar'} ${this.config().singular}?`,
    );

    if (!accepted) return;

    await this.ui.run(async () => {
      const c = this.config();

      // Autores necesita nombre, apellidos y género.
      // Tipos necesita nombre y formato.
      // Los demás catálogos envían únicamente el nombre.
      const body =
        c.endpoint === 'autores'
          ? {
              nombre: this.form.nombre.trim(),
              ap: this.form.ap,
              am: this.form.am,
              genero: this.form.genero,
            }
          : c.endpoint === 'tipos'
            ? {
                nombre: this.form.nombre.trim(),
                sw: Number(this.form.sw),
              }
            : {
                nombre: this.form.nombre.trim(),
              };
      ///
      //manda el nivel al backend solo cuando es editoriales 
      /*if (c.endpoint === 'editoriales') {
        Object.assign(body, { nivel: this.form.nivel });
      }*/
      // Obtiene el identificador usando la clave del catálogo.
      await this.service.save(
        c.endpoint,
        this.record()?.[c.key],
        body,
      );

      this.saved.emit();
    });
  }
}