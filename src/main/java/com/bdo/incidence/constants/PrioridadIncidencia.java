package com.bdo.incidence.constants;

public enum PrioridadIncidencia {  
    BAJA("BAJA"),
    MEDIA("MEDIA"),
    ALTA("ALTA");
    
    private final String value;

    PrioridadIncidencia(final String value) {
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
