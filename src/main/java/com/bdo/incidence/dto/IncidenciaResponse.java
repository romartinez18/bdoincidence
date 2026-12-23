package com.bdo.incidence.dto;

import com.bdo.incidence.constants.EstadoIncidencia;
import com.bdo.incidence.constants.PrioridadIncidencia;
import java.time.LocalDateTime;

public record IncidenciaResponse(
    Long id,
    String titulo,
    String descripcion,
    PrioridadIncidencia prioridad,
    EstadoIncidencia estado,
    LocalDateTime fechaCreacion,
    UsuarioResponse usuarioAsignado
) {
}
