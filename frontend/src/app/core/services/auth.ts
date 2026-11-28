// Herramientas de Angular para compartir el servicio y mantener su estado.
import { Injectable, inject, signal } from '@angular/core';

// Dependencias de conexión y modelos de datos.
import { ApiService } from './api';
import { CatalogRow, Cuenta } from '../models/api.models';
import { Role } from '../models/role';
import { User } from '../models/user';

// Conserva la importación de Role utilizada por tu cabecera actual.
export type { Role } from '../models/role';

// Nombres utilizados para guardar el token y el rol seleccionado.
const TOKEN_KEY = 'auth_token';
const ROLE_KEY = 'auth_role';

// Construye el estado inicial de una persona sin sesión.
const guest = (): User => ({
  nombre: 'Invitado',
  apellidos: '',
  usuario: 'Invitado',
  roles: [],
  isAuthenticated: false,
});

// Describe la respuesta de la petición de login.
interface LoginResponse {
  token: string;
  tipo: string;
  expiresIn: number;
  usuario: Cuenta;
}

// Comparte una instancia del servicio en toda la aplicación.
@Injectable({ providedIn: 'root' })
export class AuthService {
  private api = inject(ApiService);

  // Estado que consultan la cabecera, el menú y las pantallas.
  currentUser = signal<User>(guest());
  activeRole = signal<Role | null>(null);
  permissions = signal<string[]>([]);
  //1er cambio
  //cantidad de telefonos del usuario
  cantidadTelefonos = signal<number | null>(null);
  notice = signal('');

  // Recupera el token para las peticiones autenticadas.
  getToken(): string | null {
    return localStorage.getItem(TOKEN_KEY);
  }

  // Comprueba si el servidor incluyó un permiso en la sesión.
  can(permission: string): boolean {
    return this.permissions().includes(permission);
  }

  // Al iniciar la aplicación, comprueba la sesión con el servidor.
  async restore(): Promise<void> {
    if (!this.getToken()) return;

    try {
      await this.refresh();
    } catch {
      this.clearSession();
      this.notice.set(
        'No se pudo recuperar la sesión. Vuelve a conectarte.',
      );
    }
  }

  // Solicita un token y después carga perfil, roles y permisos.
  async login(login: string, passwd: string): Promise<void> {
    const response = await this.api.post<LoginResponse>(
      'usuarios/login',
      {
        login: login.trim(),
        passwd,
      },
    );

    localStorage.setItem(TOKEN_KEY, response.token);
    localStorage.removeItem('auth_user');

    try {
      await this.refresh();
      this.notice.set('');
    } catch (error) {
      this.clearSession();
      throw error;
    }
  }

  // Consulta los datos reales de la cuenta y los adapta para la interfaz.
  async refresh(): Promise<void> {
    //2do cambio
    //se aumento cantidad de telefonos del usuario
    const [account, roles, permissions,cantidadTelefonos] = await Promise.all([
      this.api.get<Cuenta>('usuarios/me'),
      this.api.get<CatalogRow[]>('sesion/roles'),
      this.api.get<string[]>('sesion/permisos'),
      //3er cambio
      //esta es la nueva llamada para obtener la cantidad de telefonos del usuario
      this.api.get<number>('sesion/cantidad-telefonos'),
    ]);

    // Convierte los nombres de campos del backend al modelo Role.
    const mapped = roles.map((r) => ({
      idRol: r.codr!,
      nombreRol: r.nombre,
    }));

    const p = account.persona;

    // Actualiza el usuario mostrado en las pantallas.
    this.currentUser.set({
      id: p.codper,
      nombre: p.nombre,
      apellidos: [p.ap, p.am].filter(Boolean).join(' '),
      usuario: account.login,
      tipoper: p.tipoper,
      roles: mapped,
      isAuthenticated: true,
    });

    this.permissions.set(permissions);
    //4to cambio
    //se actualiza la cantidad de telefonos del usuario esta es lo nevo 
    this.cantidadTelefonos.set(cantidadTelefonos);

    // Recupera el rol seleccionado si todavía pertenece a la cuenta.
    this.setActiveRole(
      mapped.find(
        (r) => r.idRol === Number(localStorage.getItem(ROLE_KEY)),
      ) ||
        mapped[0] ||
        null,
    );
  }

  // Cambia el rol utilizado para organizar el menú.
  setActiveRole(role: Role | null): void {
    this.activeRole.set(role);

    if (role) {
      localStorage.setItem(ROLE_KEY, String(role.idRol));
    } else {
      localStorage.removeItem(ROLE_KEY);
    }
  }

  // Solicita al backend revocar las sesiones y luego limpia el navegador.
  async logout(): Promise<void> {
    await this.api.post('sesion/logout', {});
    this.clearSession();
  }

  // Retira los datos locales y devuelve la aplicación al estado de invitado.
  clearSession(): void {
    localStorage.removeItem(TOKEN_KEY);
    localStorage.removeItem(ROLE_KEY);
    localStorage.removeItem('auth_user');

    this.currentUser.set(guest());
    this.activeRole.set(null);
    this.permissions.set([]);
    //5to cambio
    //se limpia la cantidad de telefonos del usuario si se añaden
    this.cantidadTelefonos.set(null);
  }
}