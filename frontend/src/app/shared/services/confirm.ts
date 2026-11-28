// Injectable permite compartir el servicio y signal guarda la pregunta actual.
import { Injectable, signal } from '@angular/core';

// Comparte una única instancia de confirmaciones en la aplicación.
@Injectable({ providedIn: 'root' })
export class ConfirmService {
  // Un mensaje vacío indica que no hay una pregunta visible.
  message = signal('');

  // Guarda la función que resolverá la respuesta pendiente.
  private resolver?: (answer: boolean) => void;

  // Publica una pregunta y espera una respuesta de aceptar o cancelar.
  ask(message: string): Promise<boolean> {
    // Si ya hay una pregunta pendiente, rechaza la segunda solicitud.
    if (this.resolver) {
      return Promise.resolve(false);
    }

    this.message.set(message);

    // La promesa se resolverá cuando la ventana llame a answer().
    return new Promise((resolve) => {
      this.resolver = resolve;
    });
  }

  // Entrega la respuesta y limpia la confirmación actual.
  answer(answer: boolean): void {
    this.message.set('');
    this.resolver?.(answer);
    this.resolver = undefined;
  }
}