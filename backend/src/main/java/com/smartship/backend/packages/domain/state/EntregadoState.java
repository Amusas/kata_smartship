package com.smartship.backend.packages.domain.state;

import com.smartship.backend.packages.domain.exception.InvalidPackageStateException;
import com.smartship.backend.packages.domain.model.Package;
import com.smartship.backend.packages.domain.model.PackageStatus;

public class EntregadoState implements PackageState {
    @Override
    public void advanceTo(Package pkg, PackageStatus newStatus) {
        throw new InvalidPackageStateException("El paquete ya está ENTREGADO y no puede cambiar a " + newStatus.name() + ".");
    }

    @Override
    public PackageStatus getStatus() {
        return PackageStatus.ENTREGADO;
    }
}
