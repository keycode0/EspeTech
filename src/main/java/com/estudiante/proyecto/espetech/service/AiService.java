package com.estudiante.proyecto.espetech.service;

import com.estudiante.proyecto.espetech.domain.CategoryReportDto;
import com.estudiante.proyecto.espetech.domain.ResumenAIDto;
import com.estudiante.proyecto.espetech.domain.ResumenCategoriaDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class AiService {

    private static final Logger logger = LoggerFactory.getLogger(AiService.class);

    private static final String OPENAI_URL = "https://api.openai.com/v1/chat/completions";

    @Value("${ai.openai.api-key:}")
    private String apiKey;

    @Value("${ai.openai.model:gpt-4o}")
    private String model;

    @Value("${ai.openai.max-tokens:600}")
    private int maxTokens;

    private final RestTemplate restTemplate = new RestTemplate();

    public ResumenAIDto generateInventorySummary(Map<String, CategoryReportDto> reporte) {
        ResumenAIDto resumen = construirResumenBase(reporte);

        if (apiKey == null || apiKey.isBlank()) {
            logger.info("OpenAI API key no configurada, generando resumen local");
            resumen.setFuente("LOCAL");
            return resumen;
        }

        try {
            String prompt = buildPrompt(reporte);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(apiKey);

            Map<String, Object> requestBody = Map.of(
                "model", model,
                "max_tokens", maxTokens,
                "messages", List.of(
                    Map.of("role", "system", "content",
                        "Eres un asistente de análisis de inventario tecnológico institucional para la ESPE."),
                    Map.of("role", "user", "content", prompt)
                )
            );

            HttpEntity<Map<String, Object>> request = new HttpEntity<>(requestBody, headers);

            @SuppressWarnings("unchecked")
            ResponseEntity<Map<String, Object>> response = (ResponseEntity<Map<String, Object>>)
                (ResponseEntity<?>) restTemplate.exchange(
                    OPENAI_URL, HttpMethod.POST, request, Map.class
                );

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                @SuppressWarnings("unchecked")
                List<Map<String, Object>> choices =
                    (List<Map<String, Object>>) response.getBody().get("choices");
                if (choices != null && !choices.isEmpty()) {
                    @SuppressWarnings("unchecked")
                    Map<String, Object> message = (Map<String, Object>) choices.get(0).get("message");
                    resumen.setFuente("OPENAI");
                    resumen.setAnalisisOpenAI((String) message.get("content"));
                    return resumen;
                }
            }
        } catch (Exception e) {
            logger.error("Error al llamar OpenAI API: {}", e.getMessage());
        }

        resumen.setFuente("LOCAL");
        return resumen;
    }

    private ResumenAIDto construirResumenBase(Map<String, CategoryReportDto> reporte) {
        long totalEquipos = 0;
        BigDecimal valorTotal = BigDecimal.ZERO;
        List<ResumenCategoriaDto> detalle = new ArrayList<>();

        for (CategoryReportDto dto : reporte.values()) {
            totalEquipos += dto.getCantidad();
            valorTotal = valorTotal.add(dto.getValorTotal());

            ResumenCategoriaDto cat = new ResumenCategoriaDto(
                dto.getCategoria(),
                dto.getCantidad(),
                dto.getValorTotal(),
                dto.getPrecioPromedio(),
                dto.getEquipoMasCaro().getModelo(),
                dto.getEquipoMasCaro().getPrecio()
            );
            detalle.add(cat);
        }

        ResumenAIDto resumen = new ResumenAIDto();
        resumen.setTotalEquipos(totalEquipos);
        resumen.setValorTotalInventario(valorTotal);
        resumen.setDetallePorCategoria(detalle);
        return resumen;
    }

    private String buildPrompt(Map<String, CategoryReportDto> reporte) {
        StringBuilder sb = new StringBuilder();
        sb.append("Genera un resumen ejecutivo conciso (máximo 5 oraciones) ");
        sb.append("del siguiente inventario de equipos activos (últimos 5 años):\n\n");

        for (Map.Entry<String, CategoryReportDto> entry : reporte.entrySet()) {
            CategoryReportDto dto = entry.getValue();
            sb.append(String.format(
                "- %s: %d equipos | Valor total: $%,.2f | Promedio: $%,.2f | Más caro: %s ($%,.2f)%n",
                entry.getKey(), dto.getCantidad(), dto.getValorTotal(),
                dto.getPrecioPromedio(), dto.getEquipoMasCaro().getModelo(),
                dto.getEquipoMasCaro().getPrecio()
            ));
        }

        sb.append("\nDestaca insights clave: distribución de valor, categoría prioritaria ");
        sb.append("y recomendaciones de renovación.");
        return sb.toString();
    }
}
