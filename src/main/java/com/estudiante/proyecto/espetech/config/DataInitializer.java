package com.estudiante.proyecto.espetech.config;

import com.estudiante.proyecto.espetech.domain.Categoria;
import com.estudiante.proyecto.espetech.domain.Estado;
import com.estudiante.proyecto.espetech.domain.HardwareEntity;
import com.estudiante.proyecto.espetech.persistence.HardwareRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(DataInitializer.class);

    @Autowired
    private HardwareRepository hardwareRepository;

    @Value("${app.data.init.enabled:true}")
    private boolean initEnabled;

    @Value("${app.data.init.records:10000}")
    private int numRecords;

    private static final String[] MODELOS_LAPTOP = {
        "Dell XPS 15", "HP EliteBook 840 G9", "Lenovo ThinkPad X1 Carbon",
        "Apple MacBook Pro 14", "ASUS ProArt Studiobook", "Acer ConceptD 7",
        "MSI Creator Z16", "Razer Blade 15"
    };

    private static final String[] MODELOS_PC = {
        "Dell OptiPlex 7090", "HP ProDesk 600 G8", "Lenovo ThinkCentre M90q",
        "Apple Mac Mini M2", "ASUS ExpertCenter D7", "Acer Veriton X4680G",
        "HP EliteDesk 800 G9", "Lenovo IdeaCentre 5i"
    };

    private static final String[] MODELOS_SERVIDOR = {
        "Dell PowerEdge R750", "HP ProLiant DL380 Gen10", "IBM Power E1080",
        "Lenovo ThinkSystem SR650 V2", "Cisco UCS C220 M6", "Supermicro SuperServer 6029P",
        "Fujitsu PRIMERGY RX2540 M6", "HPE ProLiant ML350 Gen10"
    };

    @Override
    public void run(String... args) throws Exception {
        if (!initEnabled) {
            logger.info("Inicializacion de datos deshabilitada (app.data.init.enabled=false)");
            return;
        }

        long existentes = hardwareRepository.count();
        if (existentes > 0) {
            logger.info("BD ya tiene {} registros. Omitiendo inicializacion.", existentes);
            return;
        }

        logger.info("Generando {} registros de hardware...", numRecords);
        long inicio = System.currentTimeMillis();

        List<HardwareEntity> registros = generarRegistros(numRecords);
        hardwareRepository.saveAll(registros);

        long tiempo = System.currentTimeMillis() - inicio;
        logger.info("Inicializacion completada: {} registros en {}ms", numRecords, tiempo);
        logger.info("ACTIVOS: {} | DE BAJA: {}",
            hardwareRepository.countByEstado(Estado.ACTIVO),
            hardwareRepository.countByEstado(Estado.DEBAJA));
    }

    private List<HardwareEntity> generarRegistros(int cantidad) {
        Random rnd = new Random(42L);
        List<HardwareEntity> lista = new ArrayList<>(cantidad);
        LocalDate hoy = LocalDate.now();
        Categoria[] categorias = Categoria.values();

        for (int i = 0; i < cantidad; i++) {
            Categoria categoria = categorias[rnd.nextInt(categorias.length)];

            String[] modelos = switch (categoria) {
                case LAPTOP   -> MODELOS_LAPTOP;
                case PC       -> MODELOS_PC;
                case SERVIDOR -> MODELOS_SERVIDOR;
            };

            BigDecimal precio = switch (categoria) {
                case LAPTOP   -> randomPrecio(rnd, 800.0, 3500.0);
                case PC       -> randomPrecio(rnd, 500.0, 2000.0);
                case SERVIDOR -> randomPrecio(rnd, 3000.0, 15000.0);
            };

            int diasAtras = rnd.nextInt(365 * 8);
            LocalDate fechaCompra = hoy.minusDays(diasAtras);

            Estado estado = rnd.nextDouble() < 0.75 ? Estado.ACTIVO : Estado.DEBAJA;

            HardwareEntity entity = new HardwareEntity(
                modelos[rnd.nextInt(modelos.length)] + " Gen" + (rnd.nextInt(5) + 1),
                categoria,
                precio,
                fechaCompra,
                estado
            );
            lista.add(entity);
        }

        return lista;
    }

    private BigDecimal randomPrecio(Random rnd, double min, double max) {
        double valor = min + (rnd.nextDouble() * (max - min));
        return BigDecimal.valueOf(valor).setScale(2, RoundingMode.HALF_UP);
    }
}
