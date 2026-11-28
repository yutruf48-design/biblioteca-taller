import { Component, OnInit, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { DatePipe } from '@angular/common';
import { ActivatedRoute } from '@angular/router';
import { Prestamo, emptyPage } from '../../../core/models/api.models';
import { UiState } from '../../../core/services/ui-state';
import { ConfirmService } from '../../../shared/services/confirm';
import { FeedbackComponent } from '../../../shared/components/feedback/feedback';
import { PaginatorComponent } from '../../../shared/components/paginator/paginator';
import { ReportViewerComponent } from '../../../shared/components/report-viewer/report-viewer';
import { PrestamoEditorComponent } from '../prestamo-editor/prestamo-editor';
import { LoanDetailComponent } from '../loan-detail/loan-detail';
import { PrestamosService } from '../prestamos.service';

// Compone el listado con el formulario, los detalles y los comprobantes.
@Component({
  selector: 'app-prestamos-page',
  standalone: true,
  imports: [
    FormsModule,
    DatePipe,
    FeedbackComponent,
    PaginatorComponent,
    ReportViewerComponent,
    PrestamoEditorComponent,
    LoanDetailComponent,
  ],
  templateUrl: './prestamos-page.html',
})
export class PrestamosPageComponent implements OnInit {
  private service = inject(PrestamosService);
  private confirm = inject(ConfirmService);
  private route = inject(ActivatedRoute);

  // La ruta determina si se consultan únicamente préstamos propios.
  own = !!this.route.snapshot.data['own'];

  ui = new UiState();
  detailUi = new UiState();
  data = emptyPage<Prestamo>();

  q = '';
  desde = '';
  hasta = '';
  estado = '1';

  editing = false;
  selected: Prestamo | null = null;
  report = '';

  private detailRequest = 0;

  // Consulta la primera página al entrar.
  ngOnInit(): void {
    void this.load();
  }

  // Valida las fechas y consulta el listado con los filtros actuales.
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
      this.data = await this.service.list(
        {
          q: this.q,
          desde: this.desde,
          hasta: this.hasta,
          estado: this.own ? '' : this.estado,
          pagina,
          tamano: 15,
        },
        this.own,
      );

      this.detailRequest++;
      this.selected = null;
    });
  }

  // Descarta respuestas antiguas al cambiar el préstamo seleccionado.
  async select(loan: Prestamo): Promise<void> {
    const ticket = ++this.detailRequest;

    this.detailUi = new UiState();
    this.selected = null;

    await this.detailUi.run(async () => {
      const row = await this.service.get(
        loan.codp,
        this.own,
      );

      if (ticket === this.detailRequest) {
        this.selected = row;
      }
    });
  }

  // Cierra el formulario y actualiza el listado después del registro.
  async saved(): Promise<void> {
    this.editing = false;
    await this.load();
    this.ui.success.set('Préstamo registrado.');
  }

  // Solicita confirmación antes de anular el préstamo.
  async cancel(loan: Prestamo): Promise<void> {
    const accepted = await this.confirm.ask(
      `¿Anular el préstamo ${loan.codp}? ` +
      'Se liberarán sus ejemplares pendientes.',
    );

    if (!accepted) return;

    await this.ui.run(async () => {
      await this.service.cancel(loan.codp);

      this.data = await this.service.list({
        q: this.q,
        desde: this.desde,
        hasta: this.hasta,
        estado: this.estado,
        pagina: 0,
        tamano: 15,
      });

      this.selected = null;
    }, 'Préstamo anulado.');
  }
}