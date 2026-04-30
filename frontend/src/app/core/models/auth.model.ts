export interface LoginRequest {
  username: string;
  password?: string; // made optional if needed, but the backend requires it for login
}

export interface TokenResponse {
  token: string;
}

export enum Role {
  ADMINISTRADOR = 'ADMINISTRADOR',
  REPARTIDOR = 'REPARTIDOR'
}
