import { Role } from './role';

// Interfaz única de Usuario.
// Incluye los campos que arma AuthService después del login.
export interface User {
  id?: number;
  nombre: string;
  apellidos: string;
  usuario: string;
  fotoUrl?: string;
  tipoper?: string;
  roles: Role[];
  isAuthenticated: boolean;
}