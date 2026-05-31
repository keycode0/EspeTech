package com.estudiante.proyecto.espetech.persistence;

import com.estudiante.proyecto.espetech.domain.Estado;
import com.estudiante.proyecto.espetech.domain.HardwareEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface HardwareRepository extends JpaRepository<HardwareEntity, Long> {

    long countByEstado(Estado estado);
}
