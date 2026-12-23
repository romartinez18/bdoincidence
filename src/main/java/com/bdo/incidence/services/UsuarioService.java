package com.bdo.incidence.services;

import com.bdo.incidence.domain.Usuario;
import com.bdo.incidence.dto.UsuarioResponse;
import com.bdo.incidence.exceptions.usuarios.UsuarioNoEncontradoException;
import com.bdo.incidence.repositories.UsuarioRepository;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class UsuarioService {
    private final UsuarioRepository usuarioRepository;
    
    public UsuarioService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }
    
    public UsuarioResponse getUserById(Long id) {
        Usuario usuario = this.usuarioRepository.findById(id).orElseThrow(
                                    () -> new UsuarioNoEncontradoException(id)
                                   );
        UsuarioResponse usuarioResponse = new UsuarioResponse(
                                                                usuario.getId(),
                                                                usuario.getNombre(),
                                                                usuario.getEmail()
                                                              );
        
        return usuarioResponse;
    }
    
    public List<UsuarioResponse> getAll() {
        List<Usuario> lusuarios = this.usuarioRepository.findAll();
        List<UsuarioResponse> lusuariosResponse = new ArrayList<>();
        
            lusuarios.forEach((usuario) -> {
                UsuarioResponse usuarioResponse = new UsuarioResponse(
                                                                usuario.getId(),
                                                                usuario.getNombre(),
                                                                usuario.getEmail()
                                                              );
                lusuariosResponse.add(usuarioResponse);
            });
            
         
        
        return lusuariosResponse;
    }
}
