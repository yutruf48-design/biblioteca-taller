// Herramientas para compartir el servicio y reaccionar al cambio de rol.
import {
  Injectable,
  effect,
  inject,
  signal,
} from '@angular/core';

import { ApiService } from './api';
import { AuthService } from './auth';
import { GrupoMenu } from '../models/menu';
import { CatalogRow } from '../models/api.models';
import { PROCESS_ROUTES } from '../config/navigation';
import { errorMessage } from './ui-state';

// Describe un menú del servidor con sus procesos asociados.
interface ServerMenu extends CatalogRow {
  procesos: CatalogRow[];
}

@Injectable({ providedIn: 'root' })
export class MenuService {
  private api = inject(ApiService);
  private auth = inject(AuthService);

  // Identifica la consulta más reciente.
  private request = 0;

  // Estado que utilizará el menú lateral.
  menus = signal<GrupoMenu[]>([]);
  loading = signal(false);
  error = signal('');

  // Solicita otro menú cuando cambia el rol activo.
  constructor() {
    effect(() => {
      const role = this.auth.activeRole();
      void this.load(role?.idRol);
    });
  }

  // Consulta y adapta los menús del rol seleccionado.
  async load(roleId?: number): Promise<void> {
    const ticket = ++this.request;

    this.menus.set([]);
    this.error.set('');
    this.loading.set(!!roleId);

    if (!roleId) return;

    try {
      const response = await this.api.get<ServerMenu[]>(
        `sesion/roles/${roleId}/menus`,
      );

      // Ignora una respuesta si mientras tanto se seleccionó otro rol.
      if (ticket !== this.request) return;

      this.menus.set(
        response
          .map((menu) => ({
            idGrupo: menu.codm!,
            nombreGrupo: menu.nombre,

            // Conserva únicamente procesos con una ruta reconocida.
            opciones: menu.procesos
              .filter((p) => !!PROCESS_ROUTES[p.codigo || ''])
              .map((p) => ({
                idProceso: p.codp!,
                nombreOp: p.nombre,
                enlace: PROCESS_ROUTES[p.codigo || ''],
              })),
          }))
          .filter((g) => g.opciones.length > 0),
      );

      // Informa si el servidor contiene procesos sin pantalla reconocida.
      if (
        response.some((m) =>
          m.procesos.some(
            (p) => !PROCESS_ROUTES[p.codigo || ''],
          ),
        )
      ) {
        this.error.set(
          'Algunas opciones del menú no tienen una pantalla reconocida. Consulta con el administrador.',
        );
      }
    } catch (e) {
      if (ticket === this.request) {
        this.error.set(errorMessage(e));
      }
    } finally {
      if (ticket === this.request) {
        this.loading.set(false);
      }
    }
  }
}