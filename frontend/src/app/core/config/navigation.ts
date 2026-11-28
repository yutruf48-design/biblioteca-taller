// Relaciona los códigos de procesos del servidor con rutas conocidas de Angular.
// El menú utilizará estas rutas para abrir las pantallas correspondientes.
export const PROCESS_ROUTES: Record<string, string> = {
  // Gestión de personas.
  PERSONAS: '/pages/personas',

  // Catálogos utilizados por los textos.
  AREAS: '/pages/areas',
  EDITORIALES: '/pages/editoriales',
  TIPOS: '/pages/tipos',
  AUTORES: '/pages/autores',

  // Obras y copias físicas.
  TEXTOS: '/pages/textos',
  EJEMPLARES: '/pages/ejemplares',

  // Operaciones de préstamo y devolución.
  PRESTAMOS: '/pages/prestamos',
  DEVOLUCIONES: '/pages/devoluciones',
  ANULAR_DEVOLUCIONES: '/pages/anular-devoluciones',

  // Catálogos de seguridad.
  ROLES: '/pages/roles',
  MENUS: '/pages/menus',

  // Relaciones entre procesos, menús, roles y usuarios.
  ASIGNAR_PROCESOS: '/pages/asignar-procesos',
  ASIGNAR_MENUS: '/pages/asignar-menus',
  ASIGNAR_ROLES: '/pages/asignar-roles',
};