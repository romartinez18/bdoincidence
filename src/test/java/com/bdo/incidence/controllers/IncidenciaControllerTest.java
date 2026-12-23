package com.bdo.incidence.controllers;

import com.bdo.incidence.constants.EstadoIncidencia;
import com.bdo.incidence.constants.PrioridadIncidencia;
import com.bdo.incidence.dto.IncidenciaResponse;
import com.bdo.incidence.services.IncidenciaService;
import com.bdo.incidence.exceptions.GlobalExceptionHandler;
import com.bdo.incidence.exceptions.incidencias.IncidenciaCerradaException;
import com.bdo.incidence.exceptions.incidencias.IncidenciaNoEncontradaException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;
import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(IncidenciaController.class)
@Import(GlobalExceptionHandler.class)
public class IncidenciaControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private IncidenciaService incidenciaService;

    // POST /incidencias
    @Test
    void crearDebeRetornar201CuandoLosDatosSonValidos() throws Exception {
        IncidenciaResponse response = crearRespuesta(1L, EstadoIncidencia.ABIERTA);

            when(incidenciaService.crear(any())).thenReturn(response);

            mockMvc.perform(
                            post("/incidencias")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("""
                                {
                                    "titulo": "Error de acceso",
                                    "descripcion": "No permite iniciar sesión",
                                    "prioridad": "ALTA",
                                    "usuarioAsignadoId": null
                                }
                                """)
                           )
                            .andExpect(status().isCreated())
                            .andExpect(jsonPath("$.id").value(1))
                            .andExpect(jsonPath("$.estado").value(EstadoIncidencia.ABIERTA));
    }

    @Test
    void crearDebeRetornar400CuandoLosDatosSonInvalidos() throws Exception {
            mockMvc.perform(
                            post("/incidencias")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("""
                                {
                                    "titulo": "",
                                    "descripcion": "Descripción de prueba",
                                    "prioridad": "ALTA",
                                    "usuarioAsignadoId": null
                                }
                                """))
                            .andExpect(status().isBadRequest());

            verify(incidenciaService, never()).crear(any());
    }

    // GET /incidencias
    @Test
    void listarDebeRetornar200() throws Exception {
        when(incidenciaService.listar(null))
                .thenReturn(
                                List.of(
                                    crearRespuesta(1L, EstadoIncidencia.ABIERTA),
                                    crearRespuesta(2L, EstadoIncidencia.EN_CURSO)
                                )
                            );

        mockMvc.perform(
                        get("/incidencias")
                       )
                        .andExpect(status().isOk())
                        .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void listarPorEstadoDebeRetornar200() throws Exception {
        when(incidenciaService.listar(EstadoIncidencia.ABIERTA))
                .thenReturn(
                                List.of(
                                    crearRespuesta(1L, EstadoIncidencia.ABIERTA)
                                )
                            );

        mockMvc.perform(
                        get("/incidencias")
                        .param("estado", "ABIERTA")
                       )
                        .andExpect(status().isOk())
                        .andExpect(jsonPath("$.length()").value(1))
                        .andExpect(jsonPath("$[0].estado").value(EstadoIncidencia.ABIERTA));

        verify(incidenciaService).listar(EstadoIncidencia.ABIERTA);
    }

    // PATCH /incidencias/{id}/estado
    @Test
    void cambiarEstadoDebeRetornar200CuandoElCambioEsValido() throws Exception {
        IncidenciaResponse response = crearRespuesta(
                                                        1L,
                                                        EstadoIncidencia.EN_CURSO
                                                     );

            when(
                    incidenciaService.cambiarEstado(
                                                    eq(1L),
                                                    eq(EstadoIncidencia.EN_CURSO)
                                                   )
                ).thenReturn(response);

            mockMvc.perform(
                            patch("/incidencias/1/estado")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("""
                                {
                                    "estado": "EN_CURSO"
                                }
                                """)
                            )
                            .andExpect(status().isOk())
                            .andExpect(jsonPath("$.estado").value("EN_CURSO"));
    }

    @Test
    void cambiarEstadoDebeRetornar409CuandoIncidenciaEstaCerrada() throws Exception {
        when(
                incidenciaService.cambiarEstado(
                                                1L,
                                                EstadoIncidencia.ABIERTA
                                               )
            ).thenThrow(new IncidenciaCerradaException(1L));

        mockMvc.perform(
                        patch("/incidencias/1/estado")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "estado": "ABIERTA"
                            }
                            """))
                        .andExpect(status().isConflict());

        verify(incidenciaService).cambiarEstado(1L, EstadoIncidencia.ABIERTA);
    }

    @Test
    void cambiarEstadoDebeRetornar404CuandoIncidenciaNoExiste() throws Exception {
        when(
                incidenciaService.cambiarEstado(
                                                99L,
                                                EstadoIncidencia.EN_CURSO
                                               )
            ).thenThrow(new IncidenciaNoEncontradaException(99L));

        mockMvc.perform(
                        patch("/incidencias/99/estado")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "estado": "EN_CURSO"
                            }
                            """)
                       )

                .andExpect(status().isNotFound());
    }

    // Método auxiliar para construir respuestas
    private IncidenciaResponse crearRespuesta(Long id, EstadoIncidencia estado) {
        return new IncidenciaResponse(
                                        id,
                                        "Incidencia de prueba",
                                        "Descripción de prueba",
                                        PrioridadIncidencia.ALTA,
                                        estado,
                                        LocalDateTime.now(),
                                        null
                                     );
    }
}
