// input permite recibir datos del padre.
// output permite comunicar la página seleccionada.
import { Component, input, output } from '@angular/core';

// Registra el componente y su plantilla.
@Component({
  selector: 'app-paginator',
  standalone: true,
  templateUrl: './paginator.html',
})
export class PaginatorComponent {
  // Número de página actual. El backend comienza en 0.
  page = input(0);

  // Cantidad total de páginas disponibles. 
  pages = input(0);

  // Cantidad total de registros que cumplen los filtros.
  total = input(0);

  // Indica si la pantalla está esperando una respuesta.
  busy = input(false);

  // Envía al padre el número de página que debe consultar.
  change = output<number>();
}