package com.bdo.incidence.repositories;

import com.bdo.incidence.constants.EstadoIncidencia;
import org.springframework.data.jpa.repository.JpaRepository;
import com.bdo.incidence.domain.Incidencia;
import java.util.List;

public interface IncidenciaRepository extends JpaRepository<Incidencia, Long> {
    List<Incidencia> findByEstado(EstadoIncidencia estado);
}
