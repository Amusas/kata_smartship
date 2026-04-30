package com.smartship.backend.packages.domain.state;

import com.smartship.backend.packages.domain.exception.InvalidPackageStateException;
import com.smartship.backend.packages.domain.model.Package;
import com.smartship.backend.packages.domain.model.PackageStatus;

public class EnTransitoState implements PackageState {
    @Override
    public void advanceTo(Package pkg, PackageStatus newStatus) {
        if (newStatus == PackageStatus.ENTREGADO) {
            pkg.setState(new EntregadoState());
        } else {
            throw new InvalidPackageStateException("Un paquete EN_TRANSITO solo puede pasar a ENTREGADO.");
        }
    }

    @Override
    public PackageStatus getStatus() {
        return PackageStatus.EN_TRANSITO;
    }
}
