package com.bdo.incidence.constants;

public enum ESTADO_INCIDENCIA {
    ABIERTA("ABIERTA"),
    EN_CURSO("EN_CURSO"),
    CERRADA("CERRADA");
    
    private final String value;

    ESTADO_INCIDENCIA(final String value) {
        this.value = value;
    }
    
    public String getValue() {
        return this.value;
    }
    
    @Override
    public String toString() {
        return this.getValue();
    }
}
