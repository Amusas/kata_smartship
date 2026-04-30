export interface LoginRequest {
  username: string;
  password: string;
}

export interface TokenResponse {
  token: string;
}

export enum Role {
  ADMINISTRADOR = 'ADMINISTRADOR',
  REPARTIDOR = 'REPARTIDOR'
}
