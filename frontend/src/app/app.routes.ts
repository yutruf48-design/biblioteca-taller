//antiguo modelo de rutas
/*// Herramientas para definir las rutas.
import { Routes } from '@angular/router';

// Componentes que ya existen en tu proyecto.
import { MainLayoutComponent } from './layout/main-layout/main-layout';
import { WelcomeComponent } from './features/pages/welcome/welcome';
import { ContentPlaceholderComponent } from './features/pages/content-placeholder/content-placeholder';

// Control de acceso y nombres permitidos de catálogos.
import { accessGuard } from './core/guards/access.guard';
import { CatalogName } from './features/catalogos/catalog.config';

// Construye una ruta de catálogo con su configuración y permiso.
const catalog = (
  name: CatalogName,
  permission: string,
): Routes[number] => ({
  path: `pages/${name}`,

  // Comprueba sesión y permisos antes de abrir la pantalla.
  canActivate: [accessGuard],

  // CatalogPage lee catalog; accessGuard lee permissions.
  data: {
    catalog: name,
    permissions: [permission],
  },

  // Carga el componente cuando se abre una ruta de catálogo.
  loadComponent: () =>
    import('./features/catalogos/catalog-page/catalog-page')
      .then((m) => m.CatalogPageComponent),
});

// Construye una ruta de asignación con su configuración y permiso.
const assignment = (
  slug: string,
  assignment: string,
  permission: string,
): Routes[number] => ({
  path: `pages/${slug}`,

  // Comprueba sesión y permisos antes de abrir la pantalla.
  canActivate: [accessGuard],

  // AsignacionesPage lee assignment; accessGuard lee permissions.
  data: {
    assignment,
    permissions: [permission],
  },

  // Carga el componente cuando se abre una ruta de asignación.
  loadComponent: () =>
    import('./features/seguridad/asignaciones/asignaciones-page')
      .then((m) => m.AsignacionesPageComponent),
});

// El diseño principal contiene las pantallas de la aplicación.
export const routes: Routes = [
  {
    path: '',
    component: MainLayoutComponent,
    children: [
      // Conserva la bienvenida hasta incorporar la consulta pública.
      {
        path: '',
        pathMatch: 'full',
        component: WelcomeComponent,
      },
      // Abre el módulo de Personas cuando la cuenta tiene el permiso requerido.
      {
        path: 'pages/personas',
        canActivate: [accessGuard],
        data: {
          permissions: ['PERSONAS'],
        },
        loadComponent: () =>
          import('./features/personas/personas-page/personas-page')
            .then((m) => m.PersonasPageComponent),
      },

      // Conserva la dirección antigua de Gestión de Usuarios.
      {
        path: 'pages/usuarios',
        redirectTo: 'pages/personas',
        pathMatch: 'full',
      },
      // Gestión de textos: carga la pantalla y verifica el permiso de acceso.
      {
        path: 'pages/textos',
        canActivate: [accessGuard],
        data: {
          permissions: ['TEXTOS'],
        },
        loadComponent: () =>
          import('./features/textos/textos-page/textos-page').then(
            (m) => m.TextosPageComponent,
          ),
      },
      // Inventario físico asociado a los textos de la biblioteca.
      {
        path: 'pages/ejemplares',
        canActivate: [accessGuard],
        data: {
          permissions: ['EJEMPLARES'],
        },
        loadComponent: () =>
          import('./features/ejemplares/ejemplares-page/ejemplares-page').then(
            (m) => m.EjemplaresPageComponent,
          ),
      },
      // Gestión administrativa de préstamos.
      {
        path: 'pages/prestamos',
        canActivate: [accessGuard],
        data: {
          permissions: ['PRESTAMOS'],
        },
        loadComponent: () =>
          import('./features/prestamos/prestamos-page/prestamos-page').then(
            (m) => m.PrestamosPageComponent,
          ),
      },

      // Consulta de los préstamos propios del usuario conectado.
      {
        path: 'mis-prestamos',
        canActivate: [accessGuard],
        data: {
          own: true,
        },
        loadComponent: () =>
          import('./features/prestamos/prestamos-page/prestamos-page').then(
            (m) => m.PrestamosPageComponent,
          ),
      },
      // Registro de devoluciones parciales o completas.
      {
        path: 'pages/devoluciones',
        canActivate: [accessGuard],
        data: {
          permissions: ['DEVOLUCIONES'],
        },
        loadComponent: () =>
          import('./features/devoluciones/devoluciones-page/devoluciones-page')
            .then((m) => m.DevolucionesPageComponent),
      },

      // Consulta y anulación de devoluciones registradas.
      {
        path: 'pages/anular-devoluciones',
        canActivate: [accessGuard],
        data: {
          permissions: ['ANULAR_DEVOLUCIONES'],
        },
        loadComponent: () =>
          import('./features/devoluciones/anulaciones-page/anulaciones-page')
            .then((m) => m.AnulacionesPageComponent),
      },
      // Pantallas de catálogos con sus permisos correspondientes.
      catalog('areas', 'AREAS'),
      catalog('editoriales', 'EDITORIALES'),
      catalog('tipos', 'TIPOS'),
      catalog('autores', 'AUTORES'),
      catalog('roles', 'ROLES'),
      catalog('menus', 'MENUS'),

            // Pantallas de asignaciones con sus permisos correspondientes.
      assignment(
        'asignar-procesos',
        'procesos',
        'ASIGNAR_PROCESOS',
      ),
      assignment(
        'asignar-menus',
        'menus',
        'ASIGNAR_MENUS',
      ),
      assignment(
        'asignar-roles',
        'roles',
        'ASIGNAR_ROLES',
      ),

      // Destino utilizado por el guard cuando falta un permiso.
      {
        path: 'sin-acceso',
        data: {
          title: 'Acceso no disponible',
          message:
            'Tu cuenta no tiene el permiso necesario para esta pantalla.',
        },
        loadComponent: () =>
          import('./features/pages/status/status')
            .then((m) => m.StatusComponent),
      },

      // Conserva las páginas provisionales de los módulos pendientes.
      {
        path: 'pages/:slug',
        canActivate: [accessGuard],
        component: ContentPlaceholderComponent,
      },
    ],
  },

  // Conserva el retorno al inicio para direcciones desconocidas.
  {
    path: '**',
    redirectTo: '',
  },
];*/
//nuevo modelo de rutas
import { Routes } from '@angular/router';
import { MainLayoutComponent } from './layout/main-layout/main-layout';
import { accessGuard } from './core/guards/access.guard';
import { CatalogName } from './features/catalogos/catalog.config';

// Reutiliza la página de catálogos con su configuración y permiso.
const catalog = (
  name: CatalogName,
  permission: string,
): Routes[number] => ({
  path: `pages/${name}`,
  canActivate: [accessGuard],
  data: {
    catalog: name,
    permissions: [permission],
  },
  loadComponent: () =>
    import('./features/catalogos/catalog-page/catalog-page').then(
      (m) => m.CatalogPageComponent,
    ),
});

// Reutiliza la página de asignaciones para las tres relaciones.
const assignment = (
  slug: string,
  assignment: string,
  permission: string,
): Routes[number] => ({
  path: `pages/${slug}`,
  canActivate: [accessGuard],
  data: {
    assignment,
    permissions: [permission],
  },
  loadComponent: () =>
    import('./features/seguridad/asignaciones/asignaciones-page').then(
      (m) => m.AsignacionesPageComponent,
    ),
});

// Las pantallas se cargan cuando se abre su ruta.
export const routes: Routes = [
  {
    path: '',
    component: MainLayoutComponent,
    children: [
      // Inicio público de la biblioteca.
      {
        path: '',
        pathMatch: 'full',
        loadComponent: () =>
          import('./features/catalogo-publico/public-page/public-page')
            .then((m) => m.PublicPageComponent),
      },

      // Gestión de personas y cuentas.
      {
        path: 'pages/personas',
        canActivate: [accessGuard],
        data: {
          permissions: ['PERSONAS'],
        },
        loadComponent: () =>
          import('./features/personas/personas-page/personas-page')
            .then((m) => m.PersonasPageComponent),
      },

      // Catálogos administrativos.
      catalog('areas', 'AREAS'),
      catalog('editoriales', 'EDITORIALES'),
      catalog('tipos', 'TIPOS'),
      catalog('autores', 'AUTORES'),
      catalog('roles', 'ROLES'),
      catalog('menus', 'MENUS'),

      // Textos y sus copias físicas.
      {
        path: 'pages/textos',
        canActivate: [accessGuard],
        data: {
          permissions: ['TEXTOS'],
        },
        loadComponent: () =>
          import('./features/textos/textos-page/textos-page')
            .then((m) => m.TextosPageComponent),
      },
      {
        path: 'pages/ejemplares',
        canActivate: [accessGuard],
        data: {
          permissions: ['EJEMPLARES'],
        },
        loadComponent: () =>
          import('./features/ejemplares/ejemplares-page/ejemplares-page')
            .then((m) => m.EjemplaresPageComponent),
      },

      // Gestión de préstamos y consulta personal.
      {
        path: 'pages/prestamos',
        canActivate: [accessGuard],
        data: {
          permissions: ['PRESTAMOS'],
        },
        loadComponent: () =>
          import('./features/prestamos/prestamos-page/prestamos-page')
            .then((m) => m.PrestamosPageComponent),
      },
      {
        path: 'mis-prestamos',
        canActivate: [accessGuard],
        data: {
          own: true,
        },
        loadComponent: () =>
          import('./features/prestamos/prestamos-page/prestamos-page')
            .then((m) => m.PrestamosPageComponent),
      },

      // Registro y anulación de devoluciones.
      {
        path: 'pages/devoluciones',
        canActivate: [accessGuard],
        data: {
          permissions: ['DEVOLUCIONES'],
        },
        loadComponent: () =>
          import('./features/devoluciones/devoluciones-page/devoluciones-page')
            .then((m) => m.DevolucionesPageComponent),
      },
      {
        path: 'pages/anular-devoluciones',
        canActivate: [accessGuard],
        data: {
          permissions: ['ANULAR_DEVOLUCIONES'],
        },
        loadComponent: () =>
          import('./features/devoluciones/anulaciones-page/anulaciones-page')
            .then((m) => m.AnulacionesPageComponent),
      },

      // Configuración de roles, menús y procesos.
      assignment(
        'asignar-procesos',
        'procesos',
        'ASIGNAR_PROCESOS',
      ),
      assignment(
        'asignar-menus',
        'menus',
        'ASIGNAR_MENUS',
      ),
      assignment(
        'asignar-roles',
        'roles',
        'ASIGNAR_ROLES',
      ),

      // Compatibilidad con enlaces anteriores.
      {
        path: 'pages/usuarios',
        redirectTo: 'pages/personas',
        pathMatch: 'full',
      },
      {
        path: 'pages/libros',
        redirectTo: 'pages/textos',
        pathMatch: 'full',
      },

      // Mensaje cuando falta el permiso requerido.
      {
        path: 'sin-acceso',
        data: {
          title: 'Acceso no disponible',
          message:
            'Tu cuenta no tiene el permiso necesario para esta pantalla.',
        },
        loadComponent: () =>
          import('./features/pages/status/status')
            .then((m) => m.StatusComponent),
      },

      // Debe permanecer al final para recoger las rutas desconocidas.
      {
        path: '**',
        data: {
          title: 'Página no encontrada',
          message:
            'La dirección solicitada no corresponde a una pantalla del sistema.',
        },
        loadComponent: () =>
          import('./features/pages/status/status')
            .then((m) => m.StatusComponent),
      },
    ],
  },
];