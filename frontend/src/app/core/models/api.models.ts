// Describe una página de resultados recibida del backend.
// T representa el tipo de registro: Persona, Texto, Prestamo, etc.
export interface Page<T> {
  contenido: T[];
  pagina: number;
  tamano: number;
  totalElementos: number;
  totalPaginas: number;
}

// Crea una página vacía para iniciar las tablas antes de recibir datos.
// La numeración de páginas del backend comienza en 0.
export const emptyPage = <T>(tamano = 15): Page<T> => ({
  contenido: [],
  pagina: 0,
  tamano,
  totalElementos: 0,
  totalPaginas: 0,
});

// Describe los filtros que podemos enviar en una consulta.
// Por ejemplo: nombre, estado, pagina o tamano.
export type Query = Record<
  string,
  string | number | boolean | null | undefined
>;

// Representa registros de catálogos que comparten nombre y estado.
// Los códigos y campos opcionales dependen del catálogo consultado.
export interface CatalogRow {
  coda?: number;
  code?: number;
  codtipo?: number;
  codr?: number;
  codm?: number;
  codp?: number;
  nombre: string;
  estado: number;
  ap?: string;
  am?: string;
  genero?: string;
  sw?: number;
  docum?: string | null;
  codigo?: string;
  enlace?: string;
  asignado?: boolean;
  //valor añadido para el exmen
  //nivel?: number;
}

// Describe los datos personales y la información de acceso relacionada.
// Los campos opcionales pueden variar según la respuesta consultada.
export interface Persona {
  codper: number;
  nombre: string;
  ap?: string;
  am?: string;
  genero: string;
  tipoper: string;
  estado: number;
  foto?: string | null;
  ci?: string | null;
  telefonos?: string[];
  login?: string | null;
  tiene_acceso?: boolean;
  usuario_estado?: number;
}

// Representa la cuenta recibida del backend y su persona asociada.
// No incluye la contraseña del usuario.
export interface Cuenta {
  login: string;
  estado: number;
  persona: Persona;
}

// Describe una obra y sus relaciones con área, editorial, autores y tipos.
// Los ejemplares físicos se representan por separado.
export interface Texto {
  codt: number;
  titulo: string;
  resumen?: string;
  isbn?: string;
  edicion?: string;
  fechapub?: string | null;
  coda: number;
  code: number;
  estado: number;
  area?: string;
  editorial?: string;
  autores: CatalogRow[];
  tipos: CatalogRow[];
}

// Representa una copia física de una obra.
// codinv identifica el ejemplar y codt identifica el texto al que pertenece.
export interface Ejemplar {
  codinv: number;
  codt: number;
  titulo: string;
  estado: number;
  disponible: boolean;
}

// Describe un ejemplar dentro del detalle de un préstamo o devolución.
export interface Detalle {
  codinv: number;
  titulo: string;
  estado?: number;
}

// Representa un préstamo y, cuando la respuesta los incluye, sus detalles.
export interface Prestamo {
  codp: number;
  codper: number;
  prestatario: string;
  fecha: string;
  fini: string;
  ffin: string;
  tipopres: string;
  estado: number;
  pendientes: number;
  detalles?: Detalle[];
  login?: string;
}

// Representa una devolución asociada a un préstamo.
// Sus detalles indican los ejemplares incluidos en esa devolución.
export interface Devolucion {
  codd: number;
  codp: number;
  prestatario: string;
  fecha: string;
  estado: number;
  detalles?: Detalle[];
  login?: string;
}

// Describe los datos de usuario utilizados en los listados de asignaciones.
export interface UsuarioLista {
  login: string;
  nombre: string;
  codper: number;
  estado: number;
}

// Une nombre y apellidos, omitiendo los valores vacíos.
// Sirve para presentar el nombre completo en las pantallas.
export const fullName = (p: {
  nombre: string;
  ap?: string;
  am?: string;
}) => [p.nombre, p.ap, p.am].filter(Boolean).join(' ');
