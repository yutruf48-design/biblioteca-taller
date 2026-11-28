/*/ Herramientas para definir el componente y comunicar eventos al contenedor.
import {
  Component,
  EventEmitter,
  Output,
  inject,
} from '@angular/core';

// Router permite navegar desde TypeScript.
// RouterLink permite crear enlaces en la plantilla.
import { Router, RouterLink } from '@angular/router';

import { AuthService } from '../../../core/services/auth';
import { FechaLiteralPipe } from '../../../shared/pipes/fecha-literal-pipe';

// Registra únicamente las dependencias utilizadas por la cabecera.
@Component({
  selector: 'app-header',
  standalone: true,
  imports: [FechaLiteralPipe, RouterLink],
  templateUrl: './header.html',
  styleUrl: './header.css',
})
export class HeaderComponent {
  // Permite consultar el usuario y el rol seleccionado.
  authService = inject(AuthService);
  private router = inject(Router);

  // Fecha que se mostrará mediante FechaLiteralPipe.
  fechaActual = new Date();

  // El contenedor principal decide cómo abrir el perfil y el menú.
  @Output() togglePopover = new EventEmitter<void>();
  @Output() toggleSidebar = new EventEmitter<void>();

  // Selecciona un rol de la cuenta y vuelve a la pantalla inicial.
  onRoleChange(event: Event): void {
    const id = Number(
      (event.target as HTMLSelectElement).value,
    );

    this.authService.setActiveRole(
      this.authService
        .currentUser()
        .roles.find((r) => r.idRol === id) || null,
    );

    void this.router.navigateByUrl('/');
  }
}*/
//nuevo formato de la hora 
import {
  Component,
  EventEmitter,
  OnInit,
  Output,
  inject,
} from '@angular/core';

import { Router, RouterLink } from '@angular/router';
import { AuthService } from '../../../core/services/auth';
import { RelojService } from '../../../core/services/reloj';
import { FechaLiteralPipe } from '../../../shared/pipes/fecha-literal-pipe';

@Component({
  selector: 'app-header',
  standalone: true,
  imports: [FechaLiteralPipe, RouterLink],
  templateUrl: './header.html',
  styleUrl: './header.css',
})
export class HeaderComponent implements OnInit {
  authService = inject(AuthService);
  reloj = inject(RelojService);

  private router = inject(Router);
  cargandoFecha = false;

  @Output() togglePopover = new EventEmitter<void>();
  @Output() toggleSidebar = new EventEmitter<void>();

  // Consulta la fecha una vez al mostrar el encabezado.
  ngOnInit(): void {
    void this.actualizarFecha();
  }

  // Permite actualizar la fecha o reintentar si falló la conexión.
  async actualizarFecha(): Promise<void> {
    if (this.cargandoFecha) return;

    this.cargandoFecha = true;

    try {
      await this.reloj.actualizar();
    } catch {
      // El servicio conserva el error que muestra la plantilla.
    } finally {
      this.cargandoFecha = false;
    }
  }

  // Cambia el rol activo y vuelve al inicio.
  onRoleChange(event: Event): void {
    const id = Number(
      (event.target as HTMLSelectElement).value,
    );

    this.authService.setActiveRole(
      this.authService.currentUser().roles.find(
        (role) => role.idRol === id,
      ) || null,
    );

    void this.router.navigateByUrl('/');
  }
}