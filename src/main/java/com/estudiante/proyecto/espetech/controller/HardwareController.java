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

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/hardware")
public class HardwareController {

    private static final Logger logger = LoggerFactory.getLogger(HardwareController.class);

    @Autowired
    private HardwareService hardwareService;

    @GetMapping("/reporte")
    public ResponseEntity<Map<String, Object>> obtenerReporte() {
        logger.info("GET /api/v1/hardware/reporte");
        long inicio = System.currentTimeMillis();
        InventoryReportDto reporte = hardwareService.generarReporteInventario();
        long tiempoEjecucionMs = System.currentTimeMillis() - inicio;

        Map<String, Object> response = new HashMap<>();
        response.put("datos", reporte);
        response.put("tiempoEjecucionMs", tiempoEjecucionMs);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("EspeTech Hardware Inventory - OK");
    }
}
