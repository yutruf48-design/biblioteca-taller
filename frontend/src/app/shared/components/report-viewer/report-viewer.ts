// Herramientas para recibir datos, emitir eventos
// y acceder al iframe de la plantilla.
import {
  Component,
  ElementRef,
  ViewChild,
  OnInit,
  inject,
  input,
  output,
} from '@angular/core';

// Tipos y herramienta para declarar el HTML autorizado del reporte.
import {
  DomSanitizer,
  SafeHtml,
} from '@angular/platform-browser';

// Servicios y componentes compartidos que ya creamos.
import { ReportService } from '../../services/report';
import { UiState } from '../../../core/services/ui-state';
import { ModalComponent } from '../modal/modal';
import { FeedbackComponent } from '../feedback/feedback';

// Registra la ventana y los mensajes utilizados en la plantilla.
@Component({
  selector: 'app-report-viewer',
  standalone: true,
  imports: [ModalComponent, FeedbackComponent],
  templateUrl: './report-viewer.html',
})
export class ReportViewerComponent implements OnInit {
  // Recibe la ruta del reporte, por ejemplo: personas/2.
  path = input.required<string>();

  // Avisa al padre cuando se solicita cerrar el visor.
  closed = output<void>();

  // Controla la carga y los errores de la consulta.
  ui = new UiState();

  // Conserva el HTML que se mostrará dentro del iframe.
  html: SafeHtml = '';

  // Obtiene el iframe identificado como #frame en la plantilla.
  @ViewChild('frame')
  frame?: ElementRef<HTMLIFrameElement>;

  // Habilita la impresión cuando el iframe termina de cargar.
  ready = false;

  private reports = inject(ReportService);
  private sanitizer = inject(DomSanitizer);

  // Abre la impresión del documento contenido en el iframe.
  print(): void {
    this.frame?.nativeElement.contentWindow?.focus();
    this.frame?.nativeElement.contentWindow?.print();
  }

  // Consulta el reporte una vez al inicializar el componente.
  ngOnInit(): void {
    void this.ui.run(async () => {
      const html = await this.reports.get(this.path());

      // Añade restricciones de recursos al documento recibido.
      // La plantilla mantiene deshabilitados los scripts del iframe.
      const document = html.replace(
        '<head>',
        `<head><meta http-equiv="Content-Security-Policy" content="default-src 'none'; style-src 'unsafe-inline'">`,
      );

      // Declara la confianza en el HTML del endpoint propio.
      // Este método no limpia ni valida el contenido recibido.
      this.html =
        this.sanitizer.bypassSecurityTrustHtml(document);
    });
  }
}