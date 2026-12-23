package com.bdo.incidence.controllers;

import com.bdo.incidence.dto.UsuarioResponse;
import com.bdo.incidence.services.UsuarioService;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.GetMapping;

@RestController
@RequestMapping(path = "/usuarios")
public class UsuarioController {
    
    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<UsuarioResponse> getUser(@PathVariable("id") long id) {
        UsuarioResponse usuario = usuarioService.getUserById(id);
        
        return ResponseEntity.ok(usuario);
    }    
    
    @GetMapping
    public ResponseEntity<List<UsuarioResponse>> getAllUsers() {
        List<UsuarioResponse> listaUsuarios = usuarioService.getAll();
        
        return ResponseEntity.ok(listaUsuarios);
    }
    
}
