package com.bdo.incidence.dto;

import com.bdo.incidence.constants.EstadoIncidencia;
import jakarta.validation.constraints.NotNull;

public record CambiarEstadoRequest(
    @NotNull(message = "El estado es obligatorio")
    EstadoIncidencia estado
) {
}
