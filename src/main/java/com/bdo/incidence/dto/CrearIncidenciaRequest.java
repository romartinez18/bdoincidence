package com.bdo.incidence.dto;

import com.bdo.incidence.constants.PrioridadIncidencia;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CrearIncidenciaRequest(
    @NotBlank(message = "El titulo es obligatorio")
    @Size(max = 100, message = "El titulo no puede superar los 100 caracteres")
    String titulo,

    String descripcion,

    @NotNull(message = "La prioridad es obligatoria")
    PrioridadIncidencia prioridad,

    Long usuarioAsignadoId
) {
}
