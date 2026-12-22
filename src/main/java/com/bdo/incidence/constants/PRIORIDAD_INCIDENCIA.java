package com.bdo.incidence.constants;

public enum PRIORIDAD_INCIDENCIA {  
    BAJA("BAJA"),
    MEDIA("MEDIA"),
    ALTA("ALTA");
    
    private final String value;

    PRIORIDAD_INCIDENCIA(final String value) {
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
