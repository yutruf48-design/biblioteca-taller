// Importamos las herramientas de Angular para crear el servicio
// y realizar peticiones HTTP con parámetros.
import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';

// Permiten esperar una respuesta HTTP y limitar el tiempo de ciertas consultas.
import { firstValueFrom, timeout } from 'rxjs';

// Utilizamos la configuración y los modelos creados anteriormente.
import { API_URL } from '../config/api.config';
import { Page, Query } from '../models/api.models';

// Hace que Angular pueda proporcionar este servicio a toda la aplicación.
@Injectable({ providedIn: 'root' })
export class ApiService {
  // Obtiene el cliente HTTP que ya está registrado en app.config.ts.
  private http = inject(HttpClient);

  // Construye la dirección completa de un endpoint.
  url(path: string): string {
    return `${API_URL}/${path}`;
  }

  // Convierte los filtros en parámetros de consulta.
  // Omite valores vacíos y conserva valores válidos como 0 y false.
  private params(query: Query): HttpParams {
    let params = new HttpParams();

    for (const [key, value] of Object.entries(query)) {
      if (value !== null && value !== undefined && value !== '') {
        params = params.set(key, value);
      }
    }

    return params;
  }

  // Consulta datos JSON y limita la espera a quince segundos.
  get<T>(path: string, query: Query = {}): Promise<T> {
    return firstValueFrom(
      this.http
        .get<T>(this.url(path), { params: this.params(query) })
        .pipe(timeout(15000)),
    );
  }

  // Envía datos para crear un registro o ejecutar una acción.
  post<T>(path: string, body: unknown): Promise<T> {
    return firstValueFrom(
      this.http.post<T>(this.url(path), body),
    );
  }

  // Envía datos para actualizar un recurso.
  // Si no se proporciona un cuerpo, utiliza un objeto vacío.
  put<T>(path: string, body: unknown = {}): Promise<T> {
    return firstValueFrom(
      this.http.put<T>(this.url(path), body),
    );
  }

  // Solicita una baja o anulación.
  // El backend determina qué significa eliminar en cada operación.
  delete<T>(path: string): Promise<T> {
    return firstValueFrom(
      this.http.delete<T>(this.url(path)),
    );
  }

  // Descarga archivos como fotografías o documentos.
  blob(path: string): Promise<Blob> {
    return firstValueFrom(
      this.http.get(this.url(path), { responseType: 'blob' }),
    );
  }

  // Obtiene una respuesta de texto, como el HTML de un reporte.
  text(path: string): Promise<string> {
    return firstValueFrom(
      this.http.get(this.url(path), { responseType: 'text' }),
    );
  }

  // Prepara un archivo para enviarlo como formulario multipart.
  // El nombre "archivo" coincide con el campo esperado por el backend.
  upload<T>(path: string, file: File): Promise<T> {
    const body = new FormData();
    body.append('archivo', file);

    return this.post<T>(path, body);
  }

  // Reúne todas las páginas de opciones para los selectores.
  // Solicita cien registros por página hasta llegar a la última.
  async options<T>(path: string, query: Query = {}): Promise<T[]> {
    const rows: T[] = [];

    for (let pagina = 0; ; pagina++) {
      const response = await this.get<Page<T>>(path, {
        ...query,
        pagina,
        tamano: 100,
      });

      rows.push(...response.contenido);

      if (pagina + 1 >= response.totalPaginas) {
        return rows;
      }
    }
  }
}