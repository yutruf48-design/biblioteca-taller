// Herramientas del componente y del formulario.
import {
  Component,
  OnInit,
  inject,
  input,
  output,
} from '@angular/core';
import { FormsModule } from '@angular/forms';

import {
  Persona,
  fullName,
} from '../../../core/models/api.models';
import { UiState } from '../../../core/services/ui-state';
import { ConfirmService } from '../../../shared/services/confirm';
import { ModalComponent } from '../../../shared/components/modal/modal';
import { FeedbackComponent } from '../../../shared/components/feedback/feedback';
import { PersonasService } from '../personas.service';
import { FieldErrorComponent } from '../../../shared/components/field-error/field-error';

// Registra los componentes utilizados por el editor de acceso.
@Component({
  selector: 'app-access-editor',
  standalone: true,
  imports: [
    FormsModule,
    ModalComponent,
    FeedbackComponent,
    FieldErrorComponent,
  ],
  templateUrl: './access-editor.html',
})
export class AccessEditorComponent implements OnInit {
  persona = input.required<Persona>();

  saved = output<void>();
  closed = output<void>();

  private service = inject(PersonasService);
  private confirm = inject(ConfirmService);

  ui = new UiState();

  login = '';
  password = '';
  repeat = '';
  name = fullName;

  // Recupera el nombre de usuario, si la persona ya tiene cuenta.
  ngOnInit(): void {
    this.login = this.persona().login || '';
  }

  // Comprueba las contraseñas y solicita crear o actualizar el acceso.
  async save(): Promise<void> {
    if (this.ui.busy()) return;
    this.ui.clear();
    if (this.password !== this.repeat) {
      //
      this.ui.fieldErrors.set({
        repeat: 'Las contraseñas no coinciden.',});
      //
      this.ui.error.set('Las contraseñas no coinciden.');
      return;
    }

    // Comprueba el tamaño en bytes UTF-8, no solo la cantidad de caracteres.
    if (new TextEncoder().encode(this.password).length > 72) {
      this.ui.fieldErrors.set({
        passwd: 'La contraseña supera los 72 bytes permitidos.',
      });
      this.ui.error.set(
        'La contraseña supera los 72 bytes permitidos.',
      );
      return;
    }

    const accepted = await this.confirm.ask(
      this.persona().login
        ? '¿Cambiar la contraseña y cerrar las sesiones anteriores de esta cuenta?'
        : '¿Asignar estos datos de acceso?',
    );

    if (!accepted) return;

    await this.ui.run(async () => {
      if (this.persona().login) {
        await this.service.password(
          this.login,
          this.password,
        );
      } else {
        await this.service.access(
          this.persona().codper,
          this.login.trim(),
          this.password,
        );
      }

      // Limpia los campos después de guardar correctamente.
      this.password = '';
      this.repeat = '';
      this.saved.emit();
    });
  }

  // Solicita cambiar el estado de una cuenta existente.
  async accountState(): Promise<void> {
    const accepted = await this.confirm.ask(
      '¿Cambiar el estado de esta cuenta? Sus sesiones anteriores se cerrarán.',
    );

    if (!accepted) return;

    await this.ui.run(async () => {
      await this.service.accountState(
        this.login,
        this.persona().usuario_estado === 1 ? 0 : 1,
      );

      this.saved.emit();
    });
  }
}