package com.bdo.incidence.services;

import com.bdo.incidence.domain.Usuario;
import com.bdo.incidence.exceptions.usuarios.UsuarioNoEncontradoException;
import com.bdo.incidence.repositories.UsuarioRepository;
import org.springframework.stereotype.Service;

@Service
public class UsuarioService {
    private final UsuarioRepository usuarioRepository;
    
    public UsuarioService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }
    
    public Usuario getUserById(Long id) {
        return this.usuarioRepository.findById(id).orElseThrow(
                                    () -> new UsuarioNoEncontradoException(id)
                                   );
    }
}
