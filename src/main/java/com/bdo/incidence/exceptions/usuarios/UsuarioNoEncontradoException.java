package com.bdo.incidence.exceptions.usuarios;

public class UsuarioNoEncontradoException extends RuntimeException {
    
    public UsuarioNoEncontradoException(Long id) {
        super("No existe el usuario con el ID: " + id);
    } 
}
