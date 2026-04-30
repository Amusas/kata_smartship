package com.smartship.backend.packages.domain.state;

import com.smartship.backend.packages.domain.exception.InvalidPackageStateException;
import com.smartship.backend.packages.domain.model.Package;
import com.smartship.backend.packages.domain.model.PackageStatus;

public class RecibidoState implements PackageState {
    @Override
    public void advanceTo(Package pkg, PackageStatus newStatus) {
        if (newStatus == PackageStatus.EN_TRANSITO) {
            pkg.setState(new EnTransitoState());
        } else {
            throw new InvalidPackageStateException("Un paquete RECIBIDO no puede pasar a " + newStatus.name() + " directamente.");
        }
    }

    @Override
    public PackageStatus getStatus() {
        return PackageStatus.RECIBIDO;
    }
}
