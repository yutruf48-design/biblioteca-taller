// Herramientas para crear el componente y leer la ruta actual.
import { Component, inject } from '@angular/core';
import { ActivatedRoute, RouterLink } from '@angular/router';

// Presenta un aviso con un enlace para regresar al inicio.
// La plantilla corta se conserva dentro del archivo, como en la entrega.
@Component({
  selector: 'app-status',
  standalone: true,
  imports: [RouterLink],
  template: `
    <section class="page-card">
      <h1>{{ title }}</h1>

      <p>{{ message }}</p>

      <a class="btn" routerLink="/">
        Volver al inicio
      </a>
    </section>
  `,
})
export class StatusComponent {
  // Obtiene la información de la ruta que abrió esta pantalla.
  private route = inject(ActivatedRoute);

  // Lee el título y el mensaje definidos en los datos de esa ruta.
  title = this.route.snapshot.data['title'] as string;
  message = this.route.snapshot.data['message'] as string;
}
