export interface OpcionMenu {
  idProceso: number;
  nombreOp: string;
  enlace: string;
  icono?: string;
}

export interface GrupoMenu {
  idGrupo: number;
  nombreGrupo: string;
  icono?: string;
  opciones: OpcionMenu[];
}