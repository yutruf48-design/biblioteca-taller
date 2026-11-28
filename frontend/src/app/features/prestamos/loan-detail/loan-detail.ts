import { Component, input, output } from '@angular/core';
import { Detalle } from '../../../core/models/api.models';

// Tabla reutilizable para consultar y seleccionar detalles de préstamos.
@Component({
  selector: 'app-loan-detail',
  standalone: true,
  templateUrl: './loan-detail.html',
})
export class LoanDetailComponent {
  // Recibe los ejemplares y el modo de presentación.
  rows = input<Detalle[]>([]);
  selectable = input(false);
  selected = input<number[]>([]);
  disabled = input(false);
  returned = input(false);

  // Comunica el inventario cuya casilla cambió.
  toggle = output<number>();
}