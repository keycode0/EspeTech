package com.estudiante.proyecto.espetech.controller;

import com.estudiante.proyecto.espetech.domain.InventoryReportDto;
import com.estudiante.proyecto.espetech.service.HardwareService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/hardware")
public class HardwareController {

    private static final Logger logger = LoggerFactory.getLogger(HardwareController.class);

    @Autowired
    private HardwareService hardwareService;

    @GetMapping("/reporte")
    public ResponseEntity<InventoryReportDto> obtenerReporte() {
        logger.info("GET /api/v1/hardware/reporte");
        InventoryReportDto reporte = hardwareService.generarReporteInventario();
        return ResponseEntity.ok(reporte);
    }

    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("EspeTech Hardware Inventory - OK");
    }
}
