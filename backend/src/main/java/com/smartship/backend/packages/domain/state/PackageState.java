package com.smartship.backend.packages.domain.state;

import com.smartship.backend.packages.domain.model.Package;
import com.smartship.backend.packages.domain.model.PackageStatus;

public interface PackageState {
    void advanceTo(Package pkg, PackageStatus newStatus);
    PackageStatus getStatus();
}
