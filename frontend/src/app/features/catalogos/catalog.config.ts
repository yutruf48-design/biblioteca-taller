// Limita los nombres a los catálogos admitidos por esta funcionalidad.
export type CatalogName =
  | 'areas'
  | 'editoriales'
  | 'tipos'
  | 'autores'
  | 'roles'
  | 'menus';

// Describe la configuración necesaria para presentar y consultar un catálogo.
export interface CatalogConfig {
  endpoint: CatalogName;
  title: string;
  singular: string;
  key: 'coda' | 'code' | 'codtipo' | 'codr' | 'codm';
  size: number;
}

// Define las particularidades de cada catálogo.
export const CATALOGS: Record<CatalogName, CatalogConfig> = {
  areas: {
    endpoint: 'areas',
    title: 'Áreas',
    singular: 'área',
    key: 'coda',
    size: 10,
  },

  editoriales: {
    endpoint: 'editoriales',
    title: 'Editoriales',
    singular: 'editorial',
    key: 'code',
    size: 10,
  },

  tipos: {
    endpoint: 'tipos',
    title: 'Tipos de texto',
    singular: 'tipo',
    key: 'codtipo',
    size: 10,
  },

  autores: {
    endpoint: 'autores',
    title: 'Autores',
    singular: 'autor',
    key: 'coda',
    size: 15,
  },

  roles: {
    endpoint: 'roles',
    title: 'Roles',
    singular: 'rol',
    key: 'codr',
    size: 15,
  },

  menus: {
    endpoint: 'menus',
    title: 'Menús',
    singular: 'menú',
    key: 'codm',
    size: 10,
  },
};