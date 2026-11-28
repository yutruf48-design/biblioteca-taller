// Importamos las herramientas para recibir datos, mantener estado
// y reaccionar cuando cambia la persona o su fotografía.
// Herramientas del componente y control de dependencias del efecto.
import {
  Component,
  OnDestroy,
  effect,
  inject,
  input,
  signal,
  untracked,
} from '@angular/core';

import { ApiService } from '../../../core/services/api';

// Muestra la fotografía disponible o un icono cuando no se pudo cargar.
// La plantilla es pequeña y permanece dentro del archivo, como en el ZIP.
@Component({
  selector: 'app-avatar',
  standalone: true,
  template: `
    @if (url()) {
      <img
        [src]="url()"
        alt="Foto de la persona"
        class="avatar"
      />
    } @else {
      <span
        class="avatar avatar-fallback"
        aria-label="Sin fotografía"
      >
        <svg
          viewBox="0 0 24 24"
          width="24"
          height="24"
          fill="currentColor"
          aria-hidden="true"
        >
          <path
            d="M12 12a4 4 0 1 0 0-8 4 4 0 0 0 0 8zm0 2c-4.4 0-8 2-8 4.5V21h16v-2.5c0-2.5-3.6-4.5-8-4.5z"
          />
        </svg>
      </span>
    }
  `,
})
export class AvatarComponent implements OnDestroy {
  // Recibe el código de la persona cuya foto debe consultarse.
  id = input<number>();

  // Permite solicitar otra carga después de cambiar la fotografía.
  revision = input(0);

  // Guarda la dirección temporal utilizada por la etiqueta img.
  url = signal('');

  private api = inject(ApiService);

  // Identifica la solicitud más reciente para ignorar respuestas antiguas.
  private ticket = 0;

  /*// Vuelve a cargar la foto cuando cambia id o revision.
  constructor() {
    effect(() => {
      const id = this.id();
      this.revision();

      void this.load(id);
    });
  }*/
 // Recarga la fotografía cuando cambia la persona o su revisión.
// Evita que las lecturas internas de url provoquen nuevas peticiones.
  constructor() {
    effect(() => {
      const id = this.id();
      this.revision();

      untracked(() => {
        void this.load(id);
      });
    });
  }

  // Descarga la fotografía mediante HTTP.
  // Así puede intervenir el interceptor que adjunta el token.
  async load(id?: number): Promise<void> {
    const ticket = ++this.ticket;

    this.release();

    if (!id) return;

    try {
      const blob = await this.api.blob(`personas/${id}/foto`);

      // Solo utiliza la respuesta si sigue siendo la solicitud actual.
      if (ticket === this.ticket) {
        this.url.set(URL.createObjectURL(blob));
      }
    } catch {
      // Si la fotografía no se pudo cargar, se muestra el icono.
    }
  }

  // Libera la dirección temporal de la fotografía anterior.
  private release(): void {
    if (this.url()) {
      URL.revokeObjectURL(this.url());
    }

    this.url.set('');
  }

  // Invalida solicitudes pendientes y libera la imagen al retirar el componente.
  ngOnDestroy(): void {
    this.ticket++;
    this.release();
  }
}