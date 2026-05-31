package com.estudiante.proyecto.espetech.domain;

import java.util.Map;

public class InventoryReportDto {

    private Map<String, CategoryReportDto> reporteImperativo;
    private Map<String, CategoryReportDto> reporteFuncional;
    private ResumenAIDto resumenAI;
    private long tiempoImperativoMs;
    private long tiempoFuncionalMs;
    private int totalRegistros;
    private int totalFiltrados;

    public InventoryReportDto() {
    }

    public Map<String, CategoryReportDto> getReporteImperativo() { return reporteImperativo; }
    public void setReporteImperativo(Map<String, CategoryReportDto> reporteImperativo) { this.reporteImperativo = reporteImperativo; }

    public Map<String, CategoryReportDto> getReporteFuncional() { return reporteFuncional; }
    public void setReporteFuncional(Map<String, CategoryReportDto> reporteFuncional) { this.reporteFuncional = reporteFuncional; }

    public ResumenAIDto getResumenAI() { return resumenAI; }
    public void setResumenAI(ResumenAIDto resumenAI) { this.resumenAI = resumenAI; }

    public long getTiempoImperativoMs() { return tiempoImperativoMs; }
    public void setTiempoImperativoMs(long tiempoImperativoMs) { this.tiempoImperativoMs = tiempoImperativoMs; }

    public long getTiempoFuncionalMs() { return tiempoFuncionalMs; }
    public void setTiempoFuncionalMs(long tiempoFuncionalMs) { this.tiempoFuncionalMs = tiempoFuncionalMs; }

    public int getTotalRegistros() { return totalRegistros; }
    public void setTotalRegistros(int totalRegistros) { this.totalRegistros = totalRegistros; }

    public int getTotalFiltrados() { return totalFiltrados; }
    public void setTotalFiltrados(int totalFiltrados) { this.totalFiltrados = totalFiltrados; }
}
