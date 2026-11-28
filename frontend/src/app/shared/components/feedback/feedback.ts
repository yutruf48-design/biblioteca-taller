// Component define el componente e input declara los datos que recibe.
import { Component, input } from '@angular/core';

// Registra la etiqueta reutilizable y su plantilla HTML.
@Component({
  selector: 'app-feedback',
  standalone: true,
  templateUrl: './feedback.html',
})
export class FeedbackComponent {
  // Indica si debe mostrarse el mensaje de carga.
  busy = input(false);

  // Recibe el mensaje de error; vacío significa que no hay mensaje.
  error = input('');

  // Recibe el mensaje de éxito; vacío significa que no hay mensaje.
  success = input('');
}
