package com.smartship.backend.packages.domain.state;

import com.smartship.backend.packages.domain.model.PackageStatus;

public class PackageStateFactory {
    public static PackageState fromStatus(PackageStatus status) {
        return switch (status) {
            case RECIBIDO -> new RecibidoState();
            case EN_TRANSITO -> new EnTransitoState();
            case ENTREGADO -> new EntregadoState();
        };
    }
}
