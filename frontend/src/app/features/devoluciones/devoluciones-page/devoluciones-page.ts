import { Component, OnInit, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { DatePipe } from '@angular/common';

import {
  Prestamo,
  emptyPage,
} from '../../../core/models/api.models';

import { UiState } from '../../../core/services/ui-state';
import { ConfirmService } from '../../../shared/services/confirm';
import { FeedbackComponent } from '../../../shared/components/feedback/feedback';
import { PaginatorComponent } from '../../../shared/components/paginator/paginator';
import { PrestamosService } from '../../prestamos/prestamos.service';
import { LoanDetailComponent } from '../../prestamos/loan-detail/loan-detail';
import { DevolucionesService } from '../devoluciones.service';
import { FieldErrorComponent } from '../../../shared/components/field-error/field-error';


// Combina el listado de préstamos con la selección de ejemplares.
@Component({
  selector: 'app-devoluciones-page',
  standalone: true,
  imports: [
    FormsModule,
    DatePipe,
    FeedbackComponent,
    PaginatorComponent,
    LoanDetailComponent,
    FieldErrorComponent,
  ],  
  templateUrl: './devoluciones-page.html',
})
export class DevolucionesPageComponent implements OnInit {
  private loans = inject(PrestamosService);
  private service = inject(DevolucionesService);
  private confirm = inject(ConfirmService);

  ui = new UiState();
  detailUi = new UiState();

  data = emptyPage<Prestamo>();
  selected: Prestamo | null = null;
  checked: number[] = [];

  q = '';
  desde = '';
  hasta = '';
  pendientes = 'true';
  inventory: number | null = null;

  private filtered: Prestamo[] | null = null;
  private ticket = 0;

  // Muestra inicialmente los préstamos con ejemplares pendientes.
  ngOnInit(): void {
    void this.load();
  }

  // Valida los filtros y consulta los préstamos.
  async load(
    pagina = 0,
    newSearch = true,
  ): Promise<void> {
    if (
      this.desde &&
      this.hasta &&
      this.hasta < this.desde
    ) {
      this.ui.error.set('Revisa el rango de fechas.');
      return;
    }

    if (
      this.inventory !== null &&
      (
        !Number.isInteger(this.inventory) ||
        this.inventory < 1
      )
    ) {
      this.ui.error.set(
        'El inventario debe ser un entero positivo.',
      );
      return;
    }

    await this.ui.run(async () => {
      const query = {
        q: this.q,
        desde: this.desde,
        hasta: this.hasta,
        estado: 1,
        pendientes: this.pendientes,
      };

      // Conserva las coincidencias por inventario al cambiar de página.
      if (this.inventory) {
        if (newSearch || !this.filtered) {
          this.filtered = await this.loans.byInventory(
            query,
            this.inventory,
          );
        }

        this.data = {
          contenido: this.filtered.slice(
            pagina * 15,
            (pagina + 1) * 15,
          ),
          pagina,
          tamano: 15,
          totalElementos: this.filtered.length,
          totalPaginas: Math.ceil(this.filtered.length / 15),
        };
      } else {
        this.filtered = null;

        this.data = await this.loans.list({
          ...query,
          pagina,
          tamano: 15,
        });
      }

      this.ticket++;
      this.selected = null;
      this.checked = [];
    });
  }

  // Consulta los ejemplares del préstamo seleccionado.
  async select(loan: Prestamo): Promise<void> {
    const ticket = ++this.ticket;

    this.detailUi = new UiState();
    this.checked = [];
    this.selected = null;

    await this.detailUi.run(async () => {
      const result = await this.loans.get(loan.codp);

      if (ticket === this.ticket) {
        this.selected = result;
      }
    });
  }

  // Marca o desmarca un inventario para incluirlo en la devolución.
  toggle(id: number): void {
    this.checked = this.checked.includes(id)
      ? this.checked.filter((item) => item !== id)
      : [...this.checked, id];
  }

  // Confirma y registra únicamente los ejemplares seleccionados.
  async save(): Promise<void> {
    if (this.detailUi.busy()) return;
    this.detailUi.clear();
    if (!this.selected || !this.checked.length) return;

    const id = this.selected.codp;
    const checked = [...this.checked];

    const accepted = await this.confirm.ask(
      `¿Registrar la devolución de ${checked.length} ` +
      `ejemplar(es) del préstamo ${id}?`,
    );

    if (!accepted) return;

    await this.detailUi.run(async () => {
      await this.service.create(id, checked);

      this.checked = [];
      await this.load();
    }, 'Devolución registrada.');
  }
}