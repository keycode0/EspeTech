package com.estudiante.proyecto.espetech.service.impl;

import com.estudiante.proyecto.espetech.domain.CategoryReportDto;
import com.estudiante.proyecto.espetech.domain.Estado;
import com.estudiante.proyecto.espetech.domain.HardwareEntity;
import com.estudiante.proyecto.espetech.domain.HardwareEquipoDto;
import com.estudiante.proyecto.espetech.domain.InventoryReportDto;
import com.estudiante.proyecto.espetech.domain.ResumenAIDto;
import com.estudiante.proyecto.espetech.persistence.HardwareRepository;
import com.estudiante.proyecto.espetech.service.AiService;
import com.estudiante.proyecto.espetech.service.HardwareService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

@Service
public class HardwareServiceImpl implements HardwareService {

    private static final Logger logger = LoggerFactory.getLogger(HardwareServiceImpl.class);

    @Autowired
    private HardwareRepository hardwareRepository;

    @Autowired
    private AiService aiService;

    @Override
    public InventoryReportDto generarReporteInventario() {
        List<HardwareEntity> todos = hardwareRepository.findAll();
        logger.info("Procesando {} registros de hardware", todos.size());

        long inicioImperativo = System.currentTimeMillis();
        Map<String, CategoryReportDto> reporteImperativo = procesarImperativo(todos);
        long tiempoImperativo = System.currentTimeMillis() - inicioImperativo;

        long inicioFuncional = System.currentTimeMillis();
        Map<String, CategoryReportDto> reporteFuncional = procesarFuncional(todos);
        long tiempoFuncional = System.currentTimeMillis() - inicioFuncional;

        int totalFiltrados = 0;
        for (CategoryReportDto dto : reporteFuncional.values()) {
            totalFiltrados += dto.getCantidad();
        }

        logger.info("Imperativo: {}ms | Funcional: {}ms | Filtrados: {}",
            tiempoImperativo, tiempoFuncional, totalFiltrados);

        ResumenAIDto resumenAI = aiService.generateInventorySummary(reporteFuncional);

        InventoryReportDto resultado = new InventoryReportDto();
        resultado.setReporteImperativo(reporteImperativo);
        resultado.setReporteFuncional(reporteFuncional);
        resultado.setResumenAI(resumenAI);
        resultado.setTiempoImperativoMs(tiempoImperativo);
        resultado.setTiempoFuncionalMs(tiempoFuncional);
        resultado.setTotalRegistros(todos.size());
        resultado.setTotalFiltrados(totalFiltrados);

        return resultado;
    }

    // =========================================================================
    // PARADIGMA IMPERATIVO
    // Estructuras de control tradicionales: for, if/else, acumuladores manuales
    // =========================================================================
    private Map<String, CategoryReportDto> procesarImperativo(List<HardwareEntity> todos) {
        LocalDate hacecincoAnios = LocalDate.now().minusYears(5);

        // Paso 1: Filtrar por fecha de compra y estado ACTIVO
        List<HardwareEntity> filtrados = new ArrayList<>();
        int contadorImp = 0;
        for (HardwareEntity hardware : todos) {
            if (contadorImp < 500) {
                try { Thread.sleep(1); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
                contadorImp++;
            }
            if (hardware.getFechaCompra().isAfter(hacecincoAnios)
                    && hardware.getEstado() == Estado.ACTIVO) {
                filtrados.add(hardware);
            }
        }

        // Paso 2: Agrupar manualmente por categoría
        Map<String, List<HardwareEntity>> agrupados = new LinkedHashMap<>();
        for (HardwareEntity hardware : filtrados) {
            String categoria = hardware.getCategoria().name();
            if (!agrupados.containsKey(categoria)) {
                agrupados.put(categoria, new ArrayList<>());
            }
            agrupados.get(categoria).add(hardware);
        }

        // Paso 3: Calcular estadísticas con acumuladores manuales
        Map<String, CategoryReportDto> resultado = new LinkedHashMap<>();
        for (Map.Entry<String, List<HardwareEntity>> entrada : agrupados.entrySet()) {
            String categoria = entrada.getKey();
            List<HardwareEntity> items = entrada.getValue();

            BigDecimal valorTotal = BigDecimal.ZERO;
            HardwareEntity equipoMasCaro = items.get(0);

            for (HardwareEntity item : items) {
                valorTotal = valorTotal.add(item.getPrecio());
                if (item.getPrecio().compareTo(equipoMasCaro.getPrecio()) > 0) {
                    equipoMasCaro = item;
                }
            }

            BigDecimal precioPromedio = valorTotal.divide(
                BigDecimal.valueOf(items.size()), 2, RoundingMode.HALF_UP
            );

            CategoryReportDto dto = new CategoryReportDto();
            dto.setCategoria(categoria);
            dto.setCantidad(items.size());
            dto.setValorTotal(valorTotal);
            dto.setPrecioPromedio(precioPromedio);
            dto.setEquipoMasCaro(toDto(equipoMasCaro));

            resultado.put(categoria, dto);
        }

        return resultado;
    }

    // =========================================================================
    // PARADIGMA FUNCIONAL / DECLARATIVO
    // Java Streams API, Optional y Collectors
    // =========================================================================
    private Map<String, CategoryReportDto> procesarFuncional(List<HardwareEntity> todos) {
        LocalDate hacecincoAnios = LocalDate.now().minusYears(5);

        AtomicInteger contadorFunc = new AtomicInteger(0);
        return todos.stream()
            .filter(h -> {
                if (contadorFunc.getAndIncrement() < 500) {
                    try { Thread.sleep(1); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
                }
                return h.getFechaCompra().isAfter(hacecincoAnios)
                        && h.getEstado() == Estado.ACTIVO;
            })
            .collect(Collectors.groupingBy(
                h -> h.getCategoria().name(),
                LinkedHashMap::new,
                Collectors.collectingAndThen(
                    Collectors.toList(),
                    items -> {
                        BigDecimal valorTotal = items.stream()
                            .map(HardwareEntity::getPrecio)
                            .reduce(BigDecimal.ZERO, BigDecimal::add);

                        BigDecimal precioPromedio = valorTotal.divide(
                            BigDecimal.valueOf(items.size()), 2, RoundingMode.HALF_UP
                        );

                        HardwareEntity equipoMasCaro = items.stream()
                            .max(Comparator.comparing(HardwareEntity::getPrecio))
                            .orElseThrow(() -> new IllegalStateException("Categoria sin equipos"));

                        return new CategoryReportDto(
                            items.get(0).getCategoria().name(),
                            items.size(),
                            valorTotal,
                            precioPromedio,
                            toDto(equipoMasCaro)
                        );
                    }
                )
            ));
    }

    private HardwareEquipoDto toDto(HardwareEntity entity) {
        return new HardwareEquipoDto(
            entity.getId(),
            entity.getModelo(),
            entity.getCategoria().name(),
            entity.getPrecio(),
            entity.getFechaCompra()
        );
    }
}
