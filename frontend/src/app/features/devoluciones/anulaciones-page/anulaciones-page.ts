import { Component, OnInit, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { DatePipe } from '@angular/common';

import {
  Devolucion,
  emptyPage,
} from '../../../core/models/api.models';

import { UiState } from '../../../core/services/ui-state';
import { ConfirmService } from '../../../shared/services/confirm';
import { FeedbackComponent } from '../../../shared/components/feedback/feedback';
import { PaginatorComponent } from '../../../shared/components/paginator/paginator';
import { LoanDetailComponent } from '../../prestamos/loan-detail/loan-detail';
import { DevolucionesService } from '../devoluciones.service';

// Presenta las devoluciones registradas y permite consultar o anular.
@Component({
  selector: 'app-anulaciones-page',
  standalone: true,
  imports: [
    FormsModule,
    DatePipe,
    FeedbackComponent,
    PaginatorComponent,
    LoanDetailComponent,
  ],
  templateUrl: './anulaciones-page.html',
})
export class AnulacionesPageComponent implements OnInit {
  private service = inject(DevolucionesService);
  private confirm = inject(ConfirmService);

  ui = new UiState();
  detailUi = new UiState();

  data = emptyPage<Devolucion>();

  q = '';
  desde = '';
  hasta = '';
  estado = '1';

  selected: Devolucion | null = null;

  // Consulta inicialmente las devoluciones activas.
  ngOnInit(): void {
    void this.load();
  }

  // Comprueba las fechas y consulta una página de resultados.
  async load(pagina = 0): Promise<void> {
    if (
      this.desde &&
      this.hasta &&
      this.hasta < this.desde
    ) {
      this.ui.error.set('Revisa el rango de fechas.');
      return;
    }

    await this.ui.run(async () => {
      this.data = await this.service.list({
        q: this.q,
        desde: this.desde,
        hasta: this.hasta,
        estado: this.estado,
        pagina,
        tamano: 15,
      });

      this.selected = null;
    });
  }

  // Obtiene los ejemplares incluidos en la devolución elegida.
  async select(row: Devolucion): Promise<void> {
    await this.detailUi.run(async () => {
      this.selected = {
        ...row,
        ...(await this.service.get(row.codd)),
      };
    });
  }

  // Solicita confirmación antes de reabrir los pendientes del préstamo.
  async cancel(row: Devolucion): Promise<void> {
    const accepted = await this.confirm.ask(
      `¿Anular la devolución ${row.codd}? ` +
      'Sus ejemplares volverán a figurar como pendientes en el préstamo.',
    );

    if (!accepted) return;

    await this.ui.run(async () => {
      await this.service.cancel(row.codd);

      this.data = await this.service.list({
        q: this.q,
        desde: this.desde,
        hasta: this.hasta,
        estado: this.estado,
        pagina: 0,
        tamano: 15,
      });

      this.selected = null;
    }, 'Devolución anulada.');
  }
}
