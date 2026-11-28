/*/ Interfaz única de Rol para toda la app.
// idRol acepta number o string porque el backend a veces devuelve uno u otro.
export interface Role {
  idRol: number | string;
  nombreRol: string;
  descripcion?: string;
}*/
// Describe el rol utilizado por las pantallas.
// AuthService transformará codr y nombre del backend a estos campos.
export interface Role {
  idRol: number;
  nombreRol: string;
}