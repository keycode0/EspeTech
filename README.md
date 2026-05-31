# EspeTech — Sistema de Gestión de Inventario de Hardware

Sistema Spring Boot para gestionar el inventario de equipos tecnológicos de los laboratorios de la ESPE. Procesa 10,000 registros de hardware y genera reportes analíticos comparando dos paradigmas de programación: imperativo y funcional.

---

## Arquitectura del Proyecto

El proyecto sigue una arquitectura de **N capas** organizada en cuatro paquetes principales:

```
com.estudiante.proyecto.espetech/
│
├── domain/              → Modelo de negocio (entidades, enums y DTOs)
│   ├── Categoria.java          enum: LAPTOP, PC, SERVIDOR
│   ├── Estado.java             enum: ACTIVO, DEBAJA
│   ├── HardwareEntity.java     entidad JPA mapeada a tabla "hardware"
│   ├── HardwareEquipoDto.java  datos del equipo más caro por categoría
│   ├── CategoryReportDto.java  reporte por categoría
│   └── InventoryReportDto.java reporte completo devuelto al cliente
│
├── persistence/         → Acceso a datos
│   └── HardwareRepository.java  interfaz Spring Data JPA
│
├── service/             → Lógica de negocio
│   ├── HardwareService.java     interfaz del servicio principal
│   ├── AiService.java           integración con OpenAI
│   └── impl/
│       └── HardwareServiceImpl.java  algoritmos imperativo y funcional
│
├── controller/          → Capa web REST
│   └── HardwareController.java
│
└── config/              → Configuración de arranque
    └── DataInitializer.java     genera 10,000 registros al iniciar
```

---

## Tecnologías Utilizadas

| Tecnología | Versión | Uso |
|---|---|---|
| Java | 17 | Lenguaje principal |
| Spring Boot | 4.0.6 | Framework base |
| Spring Data JPA | — | Capa de persistencia |
| H2 Database | — | Base de datos en memoria (perfil dev) |
| PostgreSQL | 15 | Base de datos (perfil docker) |
| Docker Compose | — | Orquestación de contenedores |
| OpenAI API | gpt-4o | Resumen de inventario con IA |

> No se utiliza Lombok. Todo el código usa Java tradicional: constructores, getters y setters escritos explícitamente, inyección con `@Autowired`.

---

## Ejecutar el Proyecto

### Opción 1 — Local sin Docker (perfil `dev`)

Usa H2 en memoria. No requiere instalar ninguna base de datos.

```bash
# Windows
gradlew.bat bootRun

# Linux / Mac
./gradlew bootRun
```

- App disponible en: `http://localhost:8080`
- Consola H2: `http://localhost:8080/h2-console`
  - JDBC URL: `jdbc:h2:mem:espetech_dev`
  - Usuario: `sa` | Contraseña: *(vacío)*

### Opción 2 — Docker Compose (perfil `docker`)

Levanta la aplicación junto a PostgreSQL.

```bash
docker-compose up --build
```

- App disponible en: `http://localhost:8080`
- PostgreSQL en: `localhost:5432`

Para detener:
```bash
docker-compose down
```

---

## Perfiles de Configuración

| Archivo | Perfil | Base de datos | Cuándo usarlo |
|---|---|---|---|
| `application-dev.properties` | `dev` | H2 en memoria | Desarrollo local rápido |
| `application-docker.properties` | `docker` | PostgreSQL | Despliegue con Docker |

### Configurar la API Key de OpenAI

**Local:** agregar en `application-dev.properties`:
```properties
ai.openai.api-key=sk-...tu_key...
```

**Docker:** pasar como variable de entorno:
```bash
OPENAI_API_KEY=sk-...tu_key... docker-compose up --build
```

Si no se configura ninguna key, el sistema genera un resumen local automáticamente sin llamar a ninguna API.

---

## Endpoints REST

| Método | URL | Descripción |
|---|---|---|
| GET | `/api/v1/hardware/reporte` | Reporte completo de inventario |
| GET | `/api/v1/hardware/health` | Verificación de estado del servicio |

### Ejemplo de respuesta — `/api/v1/hardware/reporte`

```json
{
  "reporteImperativo": {
    "LAPTOP": {
      "categoria": "LAPTOP",
      "cantidad": 1243,
      "valorTotal": 2105430.50,
      "precioPromedio": 1693.83,
      "equipoMasCaro": {
        "id": 482,
        "modelo": "Dell XPS 15 Gen4",
        "categoria": "LAPTOP",
        "precio": 3499.99,
        "fechaCompra": "2022-03-15"
      }
    }
  },
  "reporteFuncional": { ... },
  "resumenAI": "=== RESUMEN DE INVENTARIO ESPE-TECH ===\n...",
  "tiempoImperativoMs": 45,
  "tiempoFuncionalMs": 12,
  "totalRegistros": 10000,
  "totalFiltrados": 3847
}
```

---

## DataInitializer

Al iniciar la aplicación, `DataInitializer` verifica si la base de datos está vacía. Si lo está, genera automáticamente **10,000 registros** de hardware con datos aleatorios pero reproducibles (semilla fija `42`):

- **Categorías:** distribuidas uniformemente entre LAPTOP, PC y SERVIDOR
- **Precios:** por rango según categoría (LAPTOP: $800–$3,500 | PC: $500–$2,000 | SERVIDOR: $3,000–$15,000)
- **Fechas de compra:** distribuidas en los últimos 8 años (algunos quedan fuera del filtro de 5 años)
- **Estado:** 75% ACTIVO, 25% DEBAJA

---

## Informe Comparativo: Paradigma Imperativo vs Funcional

### El Problema Algorítmico

Dado el conjunto de 10,000 registros, el sistema debe:

1. Filtrar equipos comprados en los **últimos 5 años** con estado **ACTIVO**
2. **Agrupar** los equipos por categoría
3. Calcular **valor total** y **precio promedio** por categoría
4. Retornar el **equipo más caro** de cada categoría

Ambos enfoques reciben exactamente los mismos datos y producen el mismo resultado. La diferencia está en cómo se escribe la solución.

---

### Paradigma Imperativo

```java
// Paso 1: Filtrar
List<HardwareEntity> filtrados = new ArrayList<>();
for (HardwareEntity hardware : todos) {
    if (hardware.getFechaCompra().isAfter(hacecincoAnios)
            && hardware.getEstado() == Estado.ACTIVO) {
        filtrados.add(hardware);
    }
}

// Paso 2: Agrupar
Map<String, List<HardwareEntity>> agrupados = new LinkedHashMap<>();
for (HardwareEntity hardware : filtrados) {
    String categoria = hardware.getCategoria().name();
    if (!agrupados.containsKey(categoria)) {
        agrupados.put(categoria, new ArrayList<>());
    }
    agrupados.get(categoria).add(hardware);
}

// Paso 3: Calcular con acumuladores manuales
for (Map.Entry<String, List<HardwareEntity>> entrada : agrupados.entrySet()) {
    BigDecimal valorTotal = BigDecimal.ZERO;
    HardwareEntity equipoMasCaro = items.get(0);
    for (HardwareEntity item : items) {
        valorTotal = valorTotal.add(item.getPrecio());
        if (item.getPrecio().compareTo(equipoMasCaro.getPrecio()) > 0) {
            equipoMasCaro = item;
        }
    }
    // ...
}
```

---

### Paradigma Funcional / Declarativo

```java
return todos.stream()
    .filter(h -> h.getFechaCompra().isAfter(hacecincoAnios)
            && h.getEstado() == Estado.ACTIVO)
    .collect(Collectors.groupingBy(
        h -> h.getCategoria().name(),
        LinkedHashMap::new,
        Collectors.collectingAndThen(
            Collectors.toList(),
            items -> {
                BigDecimal valorTotal = items.stream()
                    .map(HardwareEntity::getPrecio)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
                HardwareEntity equipoMasCaro = items.stream()
                    .max(Comparator.comparing(HardwareEntity::getPrecio))
                    .orElseThrow();
                return new CategoryReportDto(...);
            }
        )
    ));
```

---

### Comparación de Métricas

| Métrica | Imperativo | Funcional |
|---|---|---|
| Líneas de código (lógica) | ~40 líneas | ~22 líneas |
| Bucles explícitos | 3 `for` separados | 0 (implícitos en Stream) |
| Variables intermedias | 5+ (`filtrados`, `agrupados`, acumuladores) | 0 |
| Pasos visibles | 3 bloques separados | 1 pipeline continuo |
| Tiempo de ejecución típico | ~40–60 ms | ~10–20 ms |

### Legibilidad

**Imperativo:** el flujo es completamente explícito. Cada operación ocupa su propio bloque y cualquier desarrollador puede seguirlo línea por línea sin conocer Streams. Ideal para aprender y para depurar con puntos de interrupción en cada paso.

**Funcional:** la intención se declara de arriba a abajo como una oración: *filtrar → agrupar → transformar*. Requiere familiaridad con la API de Streams pero resulta más conciso y expresivo.

### Facilidad de Mantenimiento

| Cambio requerido | Imperativo | Funcional |
|---|---|---|
| Agregar un filtro nuevo | Agregar condición al `if` del primer `for` | Agregar `.filter(...)` al pipeline |
| Cambiar criterio del más caro | Modificar la comparación en el tercer `for` | Cambiar `Comparator.comparing(...)` |
| Agregar nueva estadística | Nueva variable acumuladora + lógica en el `for` | Nuevo `Collector` en el `collectingAndThen` |
| Paralelizar el procesamiento | Refactoring complejo con sincronización | Cambiar `.stream()` por `.parallelStream()` |

### Conclusión

| Criterio | Ganador |
|---|---|
| Claridad para principiantes | Imperativo |
| Concisión y expresividad | Funcional |
| Facilidad para agregar cambios | Funcional |
| Depuración paso a paso | Imperativo |
| Rendimiento y paralelización | Funcional |

Para proyectos en Java 17+ se recomienda el enfoque funcional en producción por su concisión y menor cantidad de variables de estado. El imperativo mantiene su valor pedagógico y en escenarios donde se requiere inspeccionar el estado en cada etapa del procesamiento.
