package com.bdo.incidence.services;

import com.bdo.incidence.constants.EstadoIncidencia;
import com.bdo.incidence.constants.PrioridadIncidencia;
import com.bdo.incidence.domain.Incidencia;
import com.bdo.incidence.dto.CrearIncidenciaRequest;
import com.bdo.incidence.dto.IncidenciaResponse;
import com.bdo.incidence.exceptions.incidencias.IncidenciaCerradaException;
import com.bdo.incidence.repositories.IncidenciaRepository;
import com.bdo.incidence.repositories.UsuarioRepository;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.any;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.context.ActiveProfiles;

@ActiveProfiles("test")
@ExtendWith(MockitoExtension.class)
public class IncidenciaServiceTest {
    @Mock
    private IncidenciaRepository incidenciaRepository;

    @InjectMocks
    private IncidenciaService incidenciaService;
    
    @Test
    void crearDebeGuardarIncidenciaConEstadoAbierta() {
        // Se prepararan los datos, en este caso se crea un request de 
        // incidencia sin usuario asignado
        CrearIncidenciaRequest incidenciaRequest = new CrearIncidenciaRequest(
                                                                    "Error de acceso",
                                                                    "El usuario no puede iniciar sesión",
                                                                    PrioridadIncidencia.ALTA,
                                                                    null
                                                                   );

        // Se simula el comportamiento del repositorio
        when(
                incidenciaRepository.save(
                                            any(Incidencia.class)
                                          )
            ).thenAnswer(
                            invocation -> invocation.getArgument(0)
                         );

        // Se crea la incidencia a traves del servicio
        IncidenciaResponse response = incidenciaService.crear(incidenciaRequest);

        // Se verifica el resultado
        assertNotNull(response);
        assertEquals("Error de acceso", response.titulo());
        assertEquals(PrioridadIncidencia.ALTA, response.prioridad());
        assertEquals(EstadoIncidencia.ABIERTA, response.estado());
        assertNotNull(response.fechaCreacion());

        verify(
                incidenciaRepository, 
                times(1)
              ).save( any(Incidencia.class) );
    }

    @Test
    void cambiarEstadoDebeLanzarExcepcionCuandoIncidenciaEstaCerrada() {
        // Se prepara una incidencia ya cerrada
        Long incidenciaId = 1L;
        Incidencia incidencia = new Incidencia();
            incidencia.setId(incidenciaId);
            incidencia.setEstado(EstadoIncidencia.CERRADA);

        when(
                incidenciaRepository.findById(incidenciaId)
             ).thenReturn(Optional.of(incidencia));

        // Se intenta reabrir la incidencia ya cerrada
        assertThrows(
                        IncidenciaCerradaException.class,
                        () -> incidenciaService.cambiarEstado(
                                                                incidenciaId,
                                                                EstadoIncidencia.ABIERTA
                                                              )
                    );

        // Se verifica que nunca se guardo el cambio
        verify(
                incidenciaRepository, never()
              ).save(
                      any(Incidencia.class)
                    );
    }
}
