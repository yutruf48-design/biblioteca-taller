// Herramientas del componente y navegación.
import {
  Component,
  EventEmitter,
  Output,
  inject,
} from '@angular/core';
import { Router } from '@angular/router';

import { AuthService } from '../../../core/services/auth';
import { ApiService } from '../../../core/services/api';
import { UiState } from '../../../core/services/ui-state';
import { ConfirmService } from '../../../shared/services/confirm';
import { AvatarComponent } from '../../../shared/components/avatar/avatar';
import { FeedbackComponent } from '../../../shared/components/feedback/feedback';

// Registra la fotografía y los mensajes utilizados por la plantilla.
@Component({
  selector: 'app-user-profile-popover',
  standalone: true,
  imports: [AvatarComponent, FeedbackComponent],
  templateUrl: './user-profile-popover.html',
  styleUrl: './user-profile-popover.css',
})
export class UserProfilePopoverComponent {
  authService = inject(AuthService);

  private api = inject(ApiService);
  private confirm = inject(ConfirmService);
  private router = inject(Router);

  // Eventos que escucha el contenedor principal.
  @Output() openLogin = new EventEmitter<void>();
  @Output() closePopover = new EventEmitter<void>();

  ui = new UiState();
  revision = 0;

  // Abre el login para visitantes o solicita cerrar la sesión existente.
  async onConnectOrDisconnect(): Promise<void> {
    if (!this.authService.currentUser().isAuthenticated) {
      this.openLogin.emit();
      this.closePopover.emit();
      return;
    }

    await this.ui.run(async () => {
      await this.authService.logout();
      this.closePopover.emit();
      await this.router.navigateByUrl('/');
    });
  }

  //esto hacia antes Valida, confirma y sube una fotografía al backend.
  // Envía la foto del usuario conectado; el backend verifica que pueda modificarla.
  async onFotoChange(event: Event): Promise<void> {
    const input = event.target as HTMLInputElement;
    const file = input.files?.[0];

    // Permite volver a seleccionar el mismo archivo después.
    input.value = '';

    if (!file) return;

    // Comprueba formato y tamaño antes de enviar.
    if (
      !['image/jpeg', 'image/png'].includes(file.type) ||
      file.size > 20 * 1024 * 1024
    ) {
      this.ui.error.set(
        'Selecciona una imagen JPG o PNG de hasta 20 MB.',
      );
      return;
    }

    // Espera la respuesta de la ventana de confirmación.
    if (
      !(await this.confirm.ask(
        '¿Guardar esta foto en tu perfil?',
      ))
    ) {
      return;
    }

    // Guarda la foto y solicita al avatar que vuelva a descargarla.
    await this.ui.run(async () => {
      await this.api.upload(
        `personas/${this.authService.currentUser().id}/foto`,
        file,
      );

      this.revision++;
    }, 'Fotografía actualizada.');
  }
}