// Herramientas del componente y sus eventos.
import {
  Component,
  EventEmitter,
  Output,
  inject,
} from '@angular/core';
import { RouterModule } from '@angular/router';

import { MenuService } from '../../../core/services/menu';
import { AuthService } from '../../../core/services/auth';

// Presenta la navegación utilizando los datos de los servicios.
@Component({
  selector: 'app-sidebar',
  standalone: true,
  imports: [RouterModule],
  templateUrl: './sidebar.html',
  styleUrl: './sidebar.css',
})
export class SidebarComponent {
  menuService = inject(MenuService);
  auth = inject(AuthService);

  // Avisa al contenedor cuando se selecciona un enlace.
  @Output() selected = new EventEmitter<void>();
}