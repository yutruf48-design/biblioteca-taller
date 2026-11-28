// Importamos las herramientas para registrar el servicio y obtener dependencias.
import { Injectable, inject } from '@angular/core';

// Reutilizamos el servicio común de conexión al backend.
import { ApiService } from '../../core/services/api';

// Permite utilizar este servicio desde las distintas pantallas.
@Injectable({ providedIn: 'root' })
export class ReportService {
  private api = inject(ApiService);

  // Solicita el HTML de una ficha o comprobante.
  // La visualización y la impresión corresponden al componente visor.
  get(path: string): Promise<string> {
    return this.api.text(`reportes/${path}`);
  }
}