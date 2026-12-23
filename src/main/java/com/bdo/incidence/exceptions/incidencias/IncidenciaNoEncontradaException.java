package com.bdo.incidence.exceptions.incidencias;

public class IncidenciaNoEncontradaException extends RuntimeException {
    
    public IncidenciaNoEncontradaException(Long id) {
        super("No existe la incidencia con el ID: " + id);
    } 
}
