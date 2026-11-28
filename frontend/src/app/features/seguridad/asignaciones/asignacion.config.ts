// Define los datos que necesita cada pantalla de asignaciones.
export interface AssignmentConfig {
  title: string;
  parentTitle: string;
  childTitle: string;
  parentEndpoint: string;
  parentKey: 'codm' | 'codr' | 'login';
  parentPath: string;
  childKey: 'codp' | 'codm' | 'codr';
  childPath: string;
}

// Una misma pantalla trabaja con estas tres relaciones del backend.
export const ASSIGNMENTS: Record<string, AssignmentConfig> = {
  procesos: {
    title: 'Asignar procesos a un menú',
    parentTitle: 'Menús',
    childTitle: 'Procesos',
    parentEndpoint: 'opciones/menus',
    parentKey: 'codm',
    parentPath: 'menus',
    childKey: 'codp',
    childPath: 'procesos',
  },

  menus: {
    title: 'Asignar menús a un rol',
    parentTitle: 'Roles',
    childTitle: 'Menús',
    parentEndpoint: 'opciones/roles',
    parentKey: 'codr',
    parentPath: 'roles',
    childKey: 'codm',
    childPath: 'menus',
  },

  roles: {
    title: 'Asignar roles a un usuario',
    parentTitle: 'Usuarios',
    childTitle: 'Roles',
    parentEndpoint: 'gestion-usuarios',
    parentKey: 'login',
    parentPath: 'usuarios',
    childKey: 'codr',
    childPath: 'roles',
  },
};
