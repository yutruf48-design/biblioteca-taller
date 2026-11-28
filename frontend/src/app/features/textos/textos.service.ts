import { Injectable, inject } from '@angular/core';
import { ApiService } from '../../core/services/api';

import {
  Page,
  Query,
  Texto,
  CatalogRow,
} from '../../core/models/api.models';

// Define el contenido enviado al crear o modificar un texto.
export interface TextoInput {
  titulo: string;
  resumen: string;
  isbn: string;
  edicion: string;
  fechapub: string | null;
  coda: number;
  code: number;
  autores: number[];
  tipos: {
    codtipo: number;
    docum: string | null;
  }[];
}

@Injectable({ providedIn: 'root' })
export class TextosService {
  private api = inject(ApiService);

  // Consulta el listado administrativo o el catálogo público.
  list(
    query: Query,
    publico = false,
  ): Promise<Page<Texto>> {
    return this.api.get(
      publico ? 'publico/textos' : 'textos',
      query,
    );
  }

  // Obtiene el detalle necesario para editar un texto.
  get(id: number): Promise<Texto> {
    return this.api.get(`textos/${id}`);
  }

  // Envía una creación con POST o una modificación con PUT.
  save(
    id: number | undefined,
    body: TextoInput,
  ): Promise<Texto> {
    return id
      ? this.api.put(`textos/${id}`, body)
      : this.api.post('textos', body);
  }

  // Solicita la baja lógica o la habilitación del texto.
  state(id: number, active: boolean): Promise<Texto> {
    return active
      ? this.api.put(`textos/${id}/habilitar`)
      : this.api.delete(`textos/${id}`);
  }

  // Obtiene las opciones activas para áreas, editoriales y tipos.
  options(
    name: string,
    publico = false,
  ): Promise<CatalogRow[]> {
    const base = publico ? 'publico/opciones' : 'opciones';

    return this.api.options(`${base}/${name}`, {
      estado: 1,
    });
  }

  // Sube el archivo y recibe la referencia que se guardará con el texto.
  upload(file: File): Promise<{ docum: string }> {
    return this.api.upload('archivos/documentos', file);
  }
}