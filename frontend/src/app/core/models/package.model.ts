export enum PackageStatus {
  RECIBIDO = 'RECIBIDO',
  EN_TRANSITO = 'EN_TRANSITO',
  ENTREGADO = 'ENTREGADO'
}

export interface Package {
  trackingId: string;
  weight: number;
  dimensions: string;
  recipient: string;
  status: PackageStatus;
}

export interface CreatePackageRequest {
  weight: number;
  dimensions: string;
  recipient: string;
}

export interface ChangeStateRequest {
  status: PackageStatus;
}
