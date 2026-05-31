package com.estudiante.proyecto.espetech.domain;

import java.math.BigDecimal;
import java.util.List;

public class ResumenAIDto {

    private String fuente;
    private long totalEquipos;
    private BigDecimal valorTotalInventario;
    private List<ResumenCategoriaDto> detallePorCategoria;
    private String analisisOpenAI;

    public ResumenAIDto() {
    }

    public String getFuente() { return fuente; }
    public void setFuente(String fuente) { this.fuente = fuente; }

    public long getTotalEquipos() { return totalEquipos; }
    public void setTotalEquipos(long totalEquipos) { this.totalEquipos = totalEquipos; }

    public BigDecimal getValorTotalInventario() { return valorTotalInventario; }
    public void setValorTotalInventario(BigDecimal valorTotalInventario) { this.valorTotalInventario = valorTotalInventario; }

    public List<ResumenCategoriaDto> getDetallePorCategoria() { return detallePorCategoria; }
    public void setDetallePorCategoria(List<ResumenCategoriaDto> detallePorCategoria) { this.detallePorCategoria = detallePorCategoria; }

    public String getAnalisisOpenAI() { return analisisOpenAI; }
    public void setAnalisisOpenAI(String analisisOpenAI) { this.analisisOpenAI = analisisOpenAI; }
}
