/*import { Component, EventEmitter, Output, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { AuthService } from '../../../core/services/auth';

@Component({
  selector: 'app-login-modal',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './login-modal.html',
  styleUrl: './login-modal.css'
})
export class LoginModalComponent {
  private authService = inject(AuthService);

  // 1. Definimos la salida
  @Output() closeModal = new EventEmitter<void>();

  usuario = '';
  password = '';
  errorMessage = '';

  onSubmit(): void {
    if (!this.usuario || !this.password) {
      this.errorMessage = 'Por favor complete todos los campos';
      return;
    }

    this.errorMessage = '';
/*
    this.authService.login(this.usuario, this.password).subscribe({
      next: () => {
        // 2. Al ser exitoso (200 OK), notificamos al padre para cerrar el modal
        this.closeModal.emit();
      },
      error: (err) => {
        this.errorMessage = typeof err.error === 'string' 
          ? err.error 
          : 'Usuario o contraseña incorrectos';
      }
    });
    this.authService.login(this.usuario, this.password).subscribe({
  next: (respuesta) => {
    // 👇 TEMPORAL: muestra el token en la consola del navegador (F12)
    console.log('Token recibido:', respuesta);

    this.closeModal.emit();
  },
  error: (err) => {
    this.errorMessage = typeof err.error === 'string' 
      ? err.error 
      : 'Usuario o contraseña incorrectos';
  }
});
  }

  onCancel(): void {
    // 3. Al presionar Cancelar, también notificamos para cerrar
    this.closeModal.emit();
  }
}*/
// Herramientas del componente y del formulario.
import {
  Component,
  EventEmitter,
  Output,
  inject,
} from '@angular/core';
import { FormsModule } from '@angular/forms';

import { AuthService } from '../../../core/services/auth';
import { UiState } from '../../../core/services/ui-state';
import { ModalComponent } from '../../../shared/components/modal/modal';
import { FeedbackComponent } from '../../../shared/components/feedback/feedback';
import { FieldErrorComponent } from '../../../shared/components/field-error/field-error';

// Registra los componentes utilizados por la plantilla.
@Component({
  selector: 'app-login-modal',
  standalone: true,
  imports: [FormsModule, ModalComponent, FeedbackComponent, FieldErrorComponent],
  templateUrl: './login-modal.html',
  styleUrl: './login-modal.css',
})
export class LoginModalComponent {
  private auth = inject(AuthService);

  // Avisa al contenedor que debe retirar la ventana.
  @Output() closeModal = new EventEmitter<void>();

  // Mantiene los valores del formulario y el estado de la operación.
  ui = new UiState();
  usuario = '';
  password = '';

  // Valida los campos y espera a que se complete la sesión.
  async onSubmit(): Promise<void> {
    if (this.ui.busy()) return;
    this.ui.clear();

    if (!this.usuario.trim() || !this.password) {
      this.ui.error.set('Completa usuario y contraseña.');
      return;
    }

    await this.ui.run(async () => {
      await this.auth.login(this.usuario, this.password);

      // Limpia la contraseña y cierra la ventana después del éxito.
      this.password = '';
      this.closeModal.emit();
    });
  }
}
