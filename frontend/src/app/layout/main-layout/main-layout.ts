// Herramientas del componente y seguimiento del estado de sesión.
import { Component, effect, inject } from '@angular/core';
import { Router, RouterOutlet } from '@angular/router';

import { HeaderComponent } from '../components/header/header';
import { SidebarComponent } from '../components/sidebar/sidebar';
import { UserProfilePopoverComponent } from '../components/user-profile-popover/user-profile-popover';
import { LoginModalComponent } from '../../features/auth/login-modal/login-modal';
import { ModalComponent } from '../../shared/components/modal/modal';
import { ConfirmService } from '../../shared/services/confirm';
import { AuthService } from '../../core/services/auth';

// Reúne las partes principales de la interfaz.
@Component({
  selector: 'app-main-layout',
  standalone: true,
  imports: [
    RouterOutlet,
    HeaderComponent,
    SidebarComponent,
    UserProfilePopoverComponent,
    LoginModalComponent,
    ModalComponent,
  ],
  templateUrl: './main-layout.html',
  styleUrl: './main-layout.css',
})
export class MainLayoutComponent {
  auth = inject(AuthService);
  confirm = inject(ConfirmService);
  private router = inject(Router);

  // Controla qué elementos están abiertos.
  showPopover = false;
  showLoginModal = false;
  isSidebarOpen = false;

  // Detecta la pérdida de una sesión que estaba activa.
  constructor() {
    let wasAuthenticated =
      this.auth.currentUser().isAuthenticated;

    effect(() => {
      const authenticated =
        this.auth.currentUser().isAuthenticated;

      if (wasAuthenticated && !authenticated) {
        // Cancela una confirmación pendiente y vuelve al inicio.
        this.confirm.answer(false);
        void this.router.navigateByUrl('/');
      }

      wasAuthenticated = authenticated;
    });
  }
}