package com.estudiante.proyecto.espetech.domain;

import java.math.BigDecimal;

public class CategoryReportDto {

    private String categoria;
    private long cantidad;
    private BigDecimal valorTotal;
    private BigDecimal precioPromedio;
    private HardwareEquipoDto equipoMasCaro;

    public CategoryReportDto() {
    }

    public CategoryReportDto(String categoria, long cantidad, BigDecimal valorTotal,
                              BigDecimal precioPromedio, HardwareEquipoDto equipoMasCaro) {
        this.categoria = categoria;
        this.cantidad = cantidad;
        this.valorTotal = valorTotal;
        this.precioPromedio = precioPromedio;
        this.equipoMasCaro = equipoMasCaro;
    }

    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) { this.categoria = categoria; }

    public long getCantidad() { return cantidad; }
    public void setCantidad(long cantidad) { this.cantidad = cantidad; }

    public BigDecimal getValorTotal() { return valorTotal; }
    public void setValorTotal(BigDecimal valorTotal) { this.valorTotal = valorTotal; }

    public BigDecimal getPrecioPromedio() { return precioPromedio; }
    public void setPrecioPromedio(BigDecimal precioPromedio) { this.precioPromedio = precioPromedio; }

    public HardwareEquipoDto getEquipoMasCaro() { return equipoMasCaro; }
    public void setEquipoMasCaro(HardwareEquipoDto equipoMasCaro) { this.equipoMasCaro = equipoMasCaro; }
}
