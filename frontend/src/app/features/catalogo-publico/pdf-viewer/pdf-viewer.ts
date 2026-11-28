import {
  Component,
  OnInit,
  OnDestroy,
  inject,
  input,
  output,
} from '@angular/core';

import {
  DomSanitizer,
  SafeResourceUrl,
} from '@angular/platform-browser';

import { ApiService } from '../../../core/services/api';
import { UiState } from '../../../core/services/ui-state';
import { ModalComponent } from '../../../shared/components/modal/modal';
import { FeedbackComponent } from '../../../shared/components/feedback/feedback';

// Presenta un documento obtenido mediante la API del proyecto.
@Component({
  selector: 'app-pdf-viewer',
  standalone: true,
  imports: [
    ModalComponent,
    FeedbackComponent,
  ],
  templateUrl: './pdf-viewer.html',
})
export class PdfViewerComponent implements OnInit, OnDestroy {
  path = input.required<string>();
  title = input.required<string>();
  closed = output<void>();

  ui = new UiState();

  url = '';
  safeUrl: SafeResourceUrl | null = null;

  private api = inject(ApiService);
  private sanitizer = inject(DomSanitizer);
  private alive = true;

  // Descarga el PDF una vez al abrir el componente.
  ngOnInit(): void {
    void this.ui.run(async () => {
      const blob = await this.api.blob(this.path());

      if (!this.alive) return;

      this.url = URL.createObjectURL(blob);

      // Autoriza la URL temporal creada por este componente para el iframe.
      this.safeUrl =
        this.sanitizer.bypassSecurityTrustResourceUrl(this.url);
    });
  }

  // Libera la URL temporal cuando se cierra el visor.
  ngOnDestroy(): void {
    this.alive = false;

    if (this.url) {
      URL.revokeObjectURL(this.url);
    }
  }
}
