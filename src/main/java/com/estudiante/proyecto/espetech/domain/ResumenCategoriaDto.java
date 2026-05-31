package com.estudiante.proyecto.espetech.domain;

import java.math.BigDecimal;

public class ResumenCategoriaDto {

    private String categoria;
    private long cantidad;
    private BigDecimal valorTotal;
    private BigDecimal precioPromedio;
    private String equipoMasCaroModelo;
    private BigDecimal equipoMasCaroPrecio;

    public ResumenCategoriaDto() {
    }

    public ResumenCategoriaDto(String categoria, long cantidad, BigDecimal valorTotal,
                                BigDecimal precioPromedio, String equipoMasCaroModelo,
                                BigDecimal equipoMasCaroPrecio) {
        this.categoria = categoria;
        this.cantidad = cantidad;
        this.valorTotal = valorTotal;
        this.precioPromedio = precioPromedio;
        this.equipoMasCaroModelo = equipoMasCaroModelo;
        this.equipoMasCaroPrecio = equipoMasCaroPrecio;
    }

    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) { this.categoria = categoria; }

    public long getCantidad() { return cantidad; }
    public void setCantidad(long cantidad) { this.cantidad = cantidad; }

    public BigDecimal getValorTotal() { return valorTotal; }
    public void setValorTotal(BigDecimal valorTotal) { this.valorTotal = valorTotal; }

    public BigDecimal getPrecioPromedio() { return precioPromedio; }
    public void setPrecioPromedio(BigDecimal precioPromedio) { this.precioPromedio = precioPromedio; }

    public String getEquipoMasCaroModelo() { return equipoMasCaroModelo; }
    public void setEquipoMasCaroModelo(String equipoMasCaroModelo) { this.equipoMasCaroModelo = equipoMasCaroModelo; }

    public BigDecimal getEquipoMasCaroPrecio() { return equipoMasCaroPrecio; }
    public void setEquipoMasCaroPrecio(BigDecimal equipoMasCaroPrecio) { this.equipoMasCaroPrecio = equipoMasCaroPrecio; }
}
