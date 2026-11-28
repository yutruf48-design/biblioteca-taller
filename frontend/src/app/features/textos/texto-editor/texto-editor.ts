import {
  Component,
  OnInit,
  inject,
  input,
  output,
} from '@angular/core';

import { FormsModule } from '@angular/forms';
import { CatalogRow, fullName } from '../../../core/models/api.models';
import { UiState,errorMessage, } from '../../../core/services/ui-state';
import { ConfirmService } from '../../../shared/services/confirm';
import { ModalComponent } from '../../../shared/components/modal/modal';
import { FeedbackComponent } from '../../../shared/components/feedback/feedback';
import { FieldErrorComponent } from '../../../shared/components/field-error/field-error';

import {
  RecordPickerComponent,
  PickRecord,
} from '../../../shared/components/record-picker/record-picker';

import { TextosService } from '../textos.service';

// Conserva la selección y el documento de cada tipo de texto.
interface TypeChoice {
  codtipo: number;
  nombre: string;
  sw: number;
  selected: boolean;
  docum: string | null;
  file?: File;
}

// Reúne las dependencias visuales utilizadas por el formulario.
@Component({
  selector: 'app-texto-editor',
  standalone: true,
  imports: [
    FormsModule,
    ModalComponent,
    FeedbackComponent,
    FieldErrorComponent,
    RecordPickerComponent,
  ],
  templateUrl: './texto-editor.html',
})
export class TextoEditorComponent implements OnInit {
  // Sin identificador se crea un texto; con identificador se edita.
  id = input<number>();
  saved = output<void>();
  closed = output<void>();

  private service = inject(TextosService);
  private confirm = inject(ConfirmService);

  ui = new UiState();
  ready = false;

  areas: CatalogRow[] = [];
  editoriales: CatalogRow[] = [];
  types: TypeChoice[] = [];
  authors: CatalogRow[] = [];

  picker = false;
  name = fullName;

  form = {
    titulo: '',
    resumen: '',
    isbn: '',
    edicion: '',
    fechapub: '',
    coda: 0,
    code: 0,
  };

  // Carga los catálogos y, si corresponde, los datos del texto existente.
  ngOnInit(): void {
    void this.ui.run(async () => {
      const [areas, editoriales, types] = await Promise.all(
        ['areas', 'editoriales', 'tipos'].map(
          (name) => this.service.options(name),
        ),
      );

      this.areas = areas;
      this.editoriales = editoriales;

      const existing = this.id()
        ? await this.service.get(this.id()!)
        : null;

      if (existing) {
        this.form = {
          titulo: existing.titulo,
          resumen: existing.resumen || '',
          isbn: existing.isbn || '',
          edicion: existing.edicion || '',
          fechapub: existing.fechapub || '',
          coda: existing.coda,
          code: existing.code,
        };

        this.authors = [...existing.autores];
      }

      // Conserva también los tipos ya asociados que no llegaron como activos.
      this.types = [
        ...types,
        ...(
          existing?.tipos.filter(
            (type) => !types.some(
              (option) => option.codtipo === type.codtipo,
            ),
          ) || []
        ),
      ].map((type) => ({
        codtipo: type.codtipo!,
        nombre: type.nombre,
        sw: type.sw || 0,
        selected: !!existing?.tipos.some(
          (assigned) => assigned.codtipo === type.codtipo,
        ),
        docum: existing?.tipos.find(
          (assigned) => assigned.codtipo === type.codtipo,
        )?.docum || null,
      }));

      this.ready = true;
    });
  }

  // Agrega el autor elegido y evita incluirlo más de una vez.
  addAuthor(row: PickRecord): void {
    const author = row as unknown as CatalogRow;

    if (!this.authors.some((item) => item.coda === author.coda)) {
      this.authors.push(author);
    }

    this.picker = false;
  }

  // Conserva el archivo seleccionado hasta que se confirme el guardado.
  file(type: TypeChoice, event: Event): void {
    type.file = (event.target as HTMLInputElement).files?.[0];
  }

  // Comprueba los campos necesarios antes de enviar los datos.
  async save(): Promise<void> {
    if (this.ui.busy()) return;
    this.ui.clear();

    const types = this.types.filter((type) => type.selected);

    if (
      !this.form.titulo.trim() ||
      !this.form.coda ||
      !this.form.code ||
      !this.authors.length ||
      !types.length
    ) {
      this.ui.error.set(
        'Completa título, área, editorial, al menos un autor y un tipo.',
      );
      return;
    }

    // Cada tipo digital necesita un archivo nuevo o un documento ya guardado.
    if (types.some(
      (type) => type.sw === 1 && !type.file && !type.docum,
    )) {
      this.ui.error.set(
        'Sube el PDF de cada tipo digital seleccionado.',
      );
      return;
    }

    // Comprueba la extensión y el tamaño antes de iniciar la subida.
    if (
      types.some(
        (type) =>
          type.file &&
          (
            !type.file.name.toLowerCase().endsWith('.pdf') ||
            type.file.size > 20 * 1024 * 1024
          ),
      )
    ) {
      this.ui.error.set('Selecciona archivos PDF de hasta 20 MB.');
      return;
    }

    if (
      !(await this.confirm.ask(
        '¿Guardar este texto y sus autores y tipos?',
      ))
    ) {
      return;
    }

    // Sube primero los documentos y conserva las referencias del servidor.
    await this.ui.run(async () => {
      for (const type of types) {
        if (type.sw === 1 && type.file) {
          try {
            type.docum = (
              await this.service.upload(type.file)
            ).docum;

            type.file = undefined;

          } catch (error) {
            const message =
              `PDF de «${type.nombre}»: ${errorMessage(error)}`;

            this.ui.fieldErrors.set({
              tipos: message,
            });

            throw new Error(message);
          }
        }
      }

      // Envía los identificadores de autores y tipos asociados al texto.
      await this.service.save(this.id(), {
        ...this.form,
        titulo: this.form.titulo.trim(),
        coda: Number(this.form.coda),
        code: Number(this.form.code),
        fechapub: this.form.fechapub || null,
        autores: this.authors.map((author) => author.coda!),
        tipos: types.map((type) => ({
          codtipo: type.codtipo,
          docum: type.sw === 1 ? type.docum : null,
        })),
      });

      this.saved.emit();
    });
  }
}