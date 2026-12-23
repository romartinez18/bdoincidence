package com.bdo.incidence.services;

import com.bdo.incidence.constants.EstadoIncidencia;
import com.bdo.incidence.domain.Incidencia;
import com.bdo.incidence.domain.Usuario;
import com.bdo.incidence.dto.CrearIncidenciaRequest;
import com.bdo.incidence.dto.IncidenciaResponse;
import com.bdo.incidence.dto.UsuarioResponse;
import com.bdo.incidence.exceptions.incidencias.IncidenciaCerradaException;
import com.bdo.incidence.exceptions.incidencias.IncidenciaNoEncontradaException;
import com.bdo.incidence.exceptions.usuarios.UsuarioNoEncontradoException;
import com.bdo.incidence.repositories.IncidenciaRepository;
import com.bdo.incidence.repositories.UsuarioRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class IncidenciaService {
    private final IncidenciaRepository incidenciaRepository;
    private final UsuarioRepository usuarioRepository;
    
    public IncidenciaService(
                                IncidenciaRepository incidenciaRepository,
                                UsuarioRepository usuarioRepository
                            ) {
        this.incidenciaRepository = incidenciaRepository;
        this.usuarioRepository = usuarioRepository;
    }
    
    /**
     * Crea una incidencia con estado inicial ABIERTA.
     * @param request Objeto de tipo CrearIncidenciaRequest para crear una incidencia
     * @return devuelve un objeto de tipo IncidenciaResponse con 
     */
    public IncidenciaResponse crear(CrearIncidenciaRequest request) {
        Incidencia incidencia = new Incidencia();

            incidencia.setTitulo(request.titulo());
            incidencia.setDescripcion(request.descripcion());
            incidencia.setPrioridad(request.prioridad());
            incidencia.setEstado(EstadoIncidencia.ABIERTA);
            incidencia.setFechaCreacion(LocalDateTime.now());

        if (request.usuarioAsignadoId() != null) {
            Usuario usuario = usuarioRepository
                    .findById(request.usuarioAsignadoId())
                    .orElseThrow(() ->
                            new UsuarioNoEncontradoException(
                                    request.usuarioAsignadoId()));

            incidencia.setUsuario(usuario);
        }

        Incidencia guardada = incidenciaRepository.save(incidencia);

        return toResponse(guardada);
    }

    /**
     * Lista todas las incidencias o filtra por estado.
     * @param estado
     * @return 
     */
    @Transactional
    public List<IncidenciaResponse> listar(EstadoIncidencia estado) {
        List<Incidencia> incidencias;

        if (estado == null) {
            incidencias = incidenciaRepository.findAll();
        } else {
            incidencias = incidenciaRepository.findByEstado(estado);
        }

        return incidencias.stream()
                .map(this::toResponse)
                .toList();
    }

    /**
     * Cambia el estado de una incidencia.
     * @param id
     * @param nuevoEstado
     * @return 
     */
    public IncidenciaResponse cambiarEstado(
            Long id,
            EstadoIncidencia nuevoEstado) {

        Incidencia incidencia = incidenciaRepository.findById(id).orElseThrow(
                                    () -> new IncidenciaNoEncontradaException(id)
                                   );

        // Una incidencia cerrada no puede reabrirse ni cambiar de estado.
        // Se permite repetir CERRADA -> CERRADA como operación idempotente.
        if (
            incidencia.getEstado() == EstadoIncidencia.CERRADA && 
            nuevoEstado != EstadoIncidencia.CERRADA
           ) {
            throw new IncidenciaCerradaException(id);
        }

            incidencia.setEstado(nuevoEstado);
            Incidencia actualizada = incidenciaRepository.save(incidencia);

        return toResponse(actualizada);
    }

    /**
     * Convierte una entidad JPA en el DTO de respuesta.
     */
    private IncidenciaResponse toResponse(Incidencia incidencia) {
        UsuarioResponse usuarioResponse = null;
        Usuario usuario = incidencia.getUsuario();

        if (usuario != null) {
            usuarioResponse = new UsuarioResponse(
                                                    usuario.getId(),
                                                    usuario.getNombre(),
                                                    usuario.getEmail()
                                                  );
        }

        return new IncidenciaResponse(
                                        incidencia.getId(),
                                        incidencia.getTitulo(),
                                        incidencia.getDescripcion(),
                                        incidencia.getPrioridad(),
                                        incidencia.getEstado(),
                                        incidencia.getFechaCreacion(),
                                        usuarioResponse
                                     );
    }
}
