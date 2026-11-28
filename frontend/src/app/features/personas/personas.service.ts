// Herramientas para registrar el servicio y obtener sus dependencias.
import { Injectable, inject } from '@angular/core';

import { ApiService } from '../../core/services/api';
import {
  Page,
  Persona,
  Query,
} from '../../core/models/api.models';

// Describe los datos que enviamos al crear o modificar una persona.
export interface PersonaInput {
  nombre: string;
  ap: string;
  am: string;
  genero: string;
  tipoper: string;
  ci: string;
  telefonos: string[];
}

// Centraliza las peticiones relacionadas con personas y sus cuentas.
@Injectable({ providedIn: 'root' })
export class PersonasService {
  private api = inject(ApiService);

  // Consulta personas con filtros y paginación.
  list(query: Query): Promise<Page<Persona>> {
    return this.api.get('personas', query);
  }

  // Obtiene los datos completos de una persona.
  get(id: number): Promise<Persona> {
    return this.api.get(`personas/${id}`);
  }

  // Crea una persona o modifica una existente según tenga código.
  save(
    id: number | undefined,
    body: PersonaInput,
  ):Promise<Persona & { mensaje: string }> {
    return id
      ? this.api.put(`personas/${id}`, body)
      : this.api.post('personas', body);
  }

  // Solicita habilitar o dar de baja a una persona.
  state(id: number, active: boolean): Promise<Persona> {
    return active
      ? this.api.put(`personas/${id}/habilitar`)
      : this.api.delete(`personas/${id}`);
  }

  // Sube la fotografía utilizando el formulario multipart de ApiService.
  photo(id: number, file: File): Promise<unknown> {
    return this.api.upload(`personas/${id}/foto`, file);
  }

  // Crea una cuenta para una persona que todavía no tiene acceso.
  access(
    id: number,
    login: string,
    passwd: string,
  ): Promise<unknown> {
    return this.api.post(`personas/${id}/acceso`, {
      login,
      passwd,
    });
  }

  // Sustituye la contraseña de una cuenta existente.
  password(login: string, passwd: string): Promise<unknown> {
    return this.api.put(
      `gestion-usuarios/${encodeURIComponent(login)}/clave`,
      { passwd },
    );
  }

  // Habilita o deshabilita la cuenta de acceso.
  accountState(
    login: string,
    estado: number,
  ): Promise<unknown> {
    return this.api.put(
      `gestion-usuarios/${encodeURIComponent(login)}/estado`,
      { estado },
    );
  }
}