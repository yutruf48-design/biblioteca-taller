/*
// signal almacena valores que Angular puede reflejar en la interfaz.
import { signal } from '@angular/core';

// Permite reconocer errores producidos por las peticiones HTTP.
import { HttpErrorResponse } from '@angular/common/http';

// Convierte un error recibido en un mensaje para mostrar al usuario.
export function errorMessage(error: unknown): string {
  if (error instanceof HttpErrorResponse) {
    // Estado 0 indica que no se obtuvo una respuesta HTTP normal.
    if (error.status === 0) {
      return 'No se pudo conectar con el servidor. Comprueba que el backend esté iniciado.';
    }

    // La autenticación no es válida o ya venció.
    if (error.status === 401) {
      return 'La sesión no es válida o ha vencido. Inicia sesión nuevamente.';
    }

    // El servidor rechazó la operación por falta de permiso.
    if (error.status === 403) {
      return 'Tu cuenta no tiene permiso para realizar esta operación.';
    }

    // Recuperamos el contenido del error enviado por el backend.
    const body = error.error;

    // Une el mensaje principal y la lista de errores de validación.
    if (
      typeof body === 'object' &&
      body !== null &&
      !(body instanceof Blob)
    ) {
      return (
        [
          body.message,
          ...(Array.isArray(body.errors) ? body.errors : []),
        ]
          .filter(Boolean)
          .join(' · ') || 'No se pudo completar la operación.'
      );
    }

    // Permite mostrar una respuesta textual sencilla.
    // Evita mostrar directamente respuestas que parezcan HTML.
    if (typeof body === 'string' && !body.includes('<')) {
      return body;
    }
  }

  // Informa cuando una consulta superó su límite de espera.
  if (error instanceof Error && error.name === 'TimeoutError') {
    return 'El servidor tardó demasiado en responder. Intenta nuevamente.';
  }

  // Proporciona un mensaje para los demás errores.
  return error instanceof Error
    ? error.message
    : 'No se pudo completar la operación.';
}

// Agrupa el estado de una operación de la interfaz.
// Cada formulario o listado puede tener su propia instancia.
export class UiState {
  busy = signal(false);
  error = signal('');
  success = signal('');

  // Ejecuta una acción y administra su carga, éxito y error.
  async run(
    action: () => Promise<void>,
    success = '',
  ): Promise<void> {
    // Evita comenzar otra acción mientras esta instancia está ocupada.
    if (this.busy()) return;

    // Inicia la operación y limpia los mensajes anteriores.
    this.busy.set(true);
    this.error.set('');
    this.success.set('');

    try {
      // Espera a que termine la acción recibida.
      await action();

      // Muestra el mensaje de éxito cuando se proporcionó uno.
      if (success) {
        this.success.set(success);
      }
    } catch (e) {
      // Conserva el error para que la pantalla pueda mostrarlo.
      this.error.set(errorMessage(e));
    } finally {
      // Libera el estado de carga tanto si funcionó como si falló.
      this.busy.set(false);
    }
  }
}*/
import { signal } from '@angular/core';
import { HttpErrorResponse } from '@angular/common/http';
import { API_URL } from '../config/api.config';

type Fields = Record<string, string>;
type Body = Record<string, unknown>;

// Acepta únicamente mensajes de texto.
function text(value: unknown): string {
  return typeof value === 'string' ? value.trim() : '';
}

// También admite JSON recibido como texto, por ejemplo en reportes.
function bodyOf(error: unknown): Body {
  if (!(error instanceof HttpErrorResponse)) {
    return {};
  }

  let body: unknown = error.error;

  if (typeof body === 'string') {
    try {
      body = JSON.parse(body);
    } catch {
      return {};
    }
  }

  return typeof body === 'object'
    && body !== null
    && !Array.isArray(body)
    && !(body instanceof Blob)
      ? body as Body
      : {};
}

// Extrae los errores asociados a campos del formulario.
function fieldsOf(error: unknown): Fields {
  const value = bodyOf(error)['fieldErrors'];

  if (
    !value
    || typeof value !== 'object'
    || Array.isArray(value)
  ) {
    return {};
  }

  const entries = Object.entries(value)
    .filter(([, message]) => !!text(message))
    .map(([key, message]) => [
      key === 'passwdDentroLimite' ? 'passwd' : key,
      text(message),
    ]);

  return Object.fromEntries(entries);
}

// Una descarga puede recibir su error JSON dentro de un Blob.
async function normalizeError(error: unknown): Promise<unknown> {
  if (
    !(error instanceof HttpErrorResponse)
    || !(error.error instanceof Blob)
  ) {
    return error;
  }

  try {
    const body = JSON.parse(await error.error.text());

    return new HttpErrorResponse({
      error: body,
      status: error.status,
      statusText: error.statusText,
      headers: error.headers,
      url: error.url || undefined,
    });
  } catch {
    return error;
  }
}

// Prepara un mensaje legible para cualquier pantalla.
export function errorMessage(error: unknown): string {
  if (error instanceof HttpErrorResponse) {
    if (error.status === 0) {
      return 'No se pudo conectar con el servidor. '
        + 'Revisa la conexión e intenta nuevamente.';
    }

    const body = bodyOf(error);
    const message = text(body['message']);

    // Distingue un login rechazado de una petición con sesión inválida.
    if (error.status === 401) {
      const url = (error.url || '')
        .split(/[?#]/)[0]
        .replace(/\/$/, '');

      return url === `${API_URL}/usuarios/login`
        ? message
          || 'Usuario o contraseña incorrectos, o cuenta no disponible.'
        : 'La sesión no es válida o ha vencido. Inicia sesión nuevamente.';
    }

    const errors = body['errors'];

    const details = Array.isArray(errors)
      ? errors.map(text).filter(Boolean)
      : [];

    const messages = [
      message,
      ...(
        details.length
          ? details
          : Object.values(fieldsOf(error))
      ),
    ].filter(Boolean);

    // Evita repetir exactamente el mismo mensaje.
    if (messages.length) {
      return [...new Set(messages)].join('\n');
    }

    // Respuestas de respaldo cuando no llegó un mensaje utilizable.
    switch (error.status) {
      case 400:
        return 'Revisa los datos enviados.';

      case 403:
        return 'Tu cuenta no tiene permiso para realizar esta operación.';

      case 404:
        return 'El recurso solicitado no está disponible.';

      case 409:
        return 'Los datos cambiaron o existe un conflicto. '
          + 'Actualiza la información.';

      case 413:
        return 'El archivo supera el tamaño permitido.';

      default:
        return 'No se pudo completar la operación. Intenta nuevamente.';
    }
  }

  if (error instanceof Error && error.name === 'TimeoutError') {
    return 'El servidor tardó demasiado en responder. Intenta nuevamente.';
  }

  return error instanceof Error && error.message
    ? error.message
    : 'No se pudo completar la operación.';
}

// Cada formulario o listado mantiene su propia instancia.
export class UiState {
  busy = signal(false);
  error = signal('');
  success = signal('');

  fieldErrors = signal<Fields>({});

  // Limpia los mensajes sin modificar el estado de carga.
  clear(): void {
    this.error.set('');
    this.success.set('');
    this.fieldErrors.set({});
  }

  // Obtiene un campo exacto o los errores de un grupo.
  fieldError(field: string): string {
    const messages = Object.entries(this.fieldErrors())
      .filter(([key]) =>
        key === field
        || key.startsWith(`${field}[`)
        || key.startsWith(`${field}.`)
      )
      .map(([, message]) => message);

    return [...new Set(messages)].join('\n');
  }

  // Ejecuta una acción y conserva los mensajes generales y por campo.
  async run(
    action: () => Promise<void>,
    success = '',
  ): Promise<void> {
    if (this.busy()) return;

    this.busy.set(true);
    this.clear();

    try {
      await action();

      if (success) {
        this.success.set(success);
      }
    } catch (error) {
      const normalized = await normalizeError(error);

      this.fieldErrors.update(current => ({
        ...current,
        ...fieldsOf(normalized),
      }));

      this.error.set(errorMessage(normalized));
    } finally {
      this.busy.set(false);
    }
  }
}