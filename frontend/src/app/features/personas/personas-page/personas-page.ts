// Herramientas del componente y los filtros del formulario.
import {
  Component,
  OnInit,
  inject,
} from '@angular/core';
import { FormsModule } from '@angular/forms';

import { PERSON_TYPES } from '../../../core/config/api.config';
import {
  Persona,
  emptyPage,
  fullName,
} from '../../../core/models/api.models';
import { UiState } from '../../../core/services/ui-state';
import { ConfirmService } from '../../../shared/services/confirm';

// Componentes reutilizables del listado.
import { AvatarComponent } from '../../../shared/components/avatar/avatar';
import { FeedbackComponent } from '../../../shared/components/feedback/feedback';
import { PaginatorComponent } from '../../../shared/components/paginator/paginator';
import { ReportViewerComponent } from '../../../shared/components/report-viewer/report-viewer';

// Formularios y servicio propios de Personas.
import { PersonaEditorComponent } from '../persona-editor/persona-editor';
import { AccessEditorComponent } from '../access-editor/access-editor';
import { PersonasService } from '../personas.service';

// Registra los componentes utilizados en la pantalla.
@Component({
  selector: 'app-personas-page',
  standalone: true,
  imports: [
    FormsModule,
    AvatarComponent,
    FeedbackComponent,
    PaginatorComponent,
    ReportViewerComponent,
    PersonaEditorComponent,
    AccessEditorComponent,
  ],
  templateUrl: './personas-page.html',
})
export class PersonasPageComponent implements OnInit {
  private service = inject(PersonasService);
  private confirm = inject(ConfirmService);

  // Estado del listado y sus filtros.
  ui = new UiState();
  data = emptyPage<Persona>();

  q = '';
  estado = '1';
  tipoper = '';

  types = PERSON_TYPES;
  name = fullName;

  // Controla las ventanas y el registro seleccionado.
  editing = false;
  id?: number;
  access: Persona | null = null;
  report = '';
  revision = 0;

  // Consulta la primera página al abrir el módulo.
  ngOnInit(): void {
    void this.load();
  }

  // Envía los filtros y solicita quince personas por página.
  async load(pagina = 0): Promise<void> {
    await this.ui.run(async () => {
      this.data = await this.service.list({
        q: this.q,
        estado: this.estado,
        tipoper: this.tipoper,
        pagina,
        tamano: 15,
      });
    });
  }

  // Sin persona abre un formulario nuevo; con persona permite editarla.
  edit(person?: Persona): void {
    this.id = person?.codper;
    this.editing = true;
  }

  // Cierra los formularios y actualiza datos y fotografías.
  async saved(): Promise<void> {
    this.editing = false;
    this.access = null;
    this.revision++;

    await this.load(this.data.pagina);

    this.ui.success.set('Datos guardados.');
  }

  // Consulta los datos completos antes de administrar la cuenta.
  async accessFor(person: Persona): Promise<void> {
    await this.ui.run(async () => {
      this.access = await this.service.get(person.codper);
    });
  }

  // Solicita confirmación antes de habilitar o dar de baja.
  async state(person: Persona): Promise<void> {
    const accepted = await this.confirm.ask(
      `¿${person.estado === 1 ? 'Dar de baja' : 'Habilitar'} a ${this.name(person)}?`,
    );

    if (!accepted) return;

    await this.ui.run(async () => {
      await this.service.state(
        person.codper,
        person.estado !== 1,
      );

      // Consulta desde la primera página después del cambio de estado.
      this.data = await this.service.list({
        q: this.q,
        estado: this.estado,
        tipoper: this.tipoper,
        pagina: 0,
        tamano: 15,
      });
    }, 'Estado actualizado.');
  }
}
