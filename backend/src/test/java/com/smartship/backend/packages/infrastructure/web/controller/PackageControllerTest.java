package com.smartship.backend.packages.infrastructure.web.controller;

import com.smartship.backend.packages.application.dto.PackageResponseDto;
import com.smartship.backend.packages.application.usecase.ChangePackageStateUseCase;
import com.smartship.backend.packages.application.usecase.CreatePackageUseCase;
import com.smartship.backend.packages.application.usecase.ListPackagesUseCase;
import com.smartship.backend.packages.domain.model.PackageStatus;
import com.smartship.backend.packages.infrastructure.web.dto.request.ChangeStateRequest;
import com.smartship.backend.packages.infrastructure.web.dto.request.CreatePackageRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.ResponseEntity;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

class PackageControllerTest {

    @Mock
    private CreatePackageUseCase createPackageUseCase;

    @Mock
    private ListPackagesUseCase listPackagesUseCase;

    @Mock
    private ChangePackageStateUseCase changePackageStateUseCase;

    @InjectMocks
    private PackageController packageController;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void createPackage() {
        CreatePackageRequest req = new CreatePackageRequest(1.0, "1", "A");
        PackageResponseDto resDto = new PackageResponseDto("T1", 1.0, "1", "A", PackageStatus.RECIBIDO);
        when(createPackageUseCase.createPackage(1.0, "1", "A")).thenReturn(resDto);

        ResponseEntity<PackageResponseDto> response = packageController.createPackage(req);
        assertEquals(201, response.getStatusCode().value());
        assertEquals("T1", response.getBody().trackingId());
    }

    @Test
    void listPackages() {
        when(listPackagesUseCase.listAll()).thenReturn(Collections.emptyList());
        ResponseEntity<List<PackageResponseDto>> res = packageController.listPackages();
        assertEquals(200, res.getStatusCode().value());
        assertEquals(0, res.getBody().size());
    }

    @Test
    void changeState() {
        ChangeStateRequest req = new ChangeStateRequest(PackageStatus.EN_TRANSITO);
        PackageResponseDto resDto = new PackageResponseDto("T1", 1.0, "1", "A", PackageStatus.EN_TRANSITO);
        when(changePackageStateUseCase.changeState("T1", PackageStatus.EN_TRANSITO)).thenReturn(resDto);

        ResponseEntity<PackageResponseDto> response = packageController.changeState("T1", req);
        assertEquals(200, response.getStatusCode().value());
        assertEquals(PackageStatus.EN_TRANSITO, response.getBody().status());
    }
}
