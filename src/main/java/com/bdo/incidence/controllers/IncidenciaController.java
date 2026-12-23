package com.bdo.incidence.controllers;

import com.bdo.incidence.constants.EstadoIncidencia;
import com.bdo.incidence.dto.CambiarEstadoRequest;
import com.bdo.incidence.dto.CrearIncidenciaRequest;
import com.bdo.incidence.dto.IncidenciaResponse;
import com.bdo.incidence.services.IncidenciaService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(path = "/incidencias")
public class IncidenciaController {
    private final IncidenciaService incidenciaService;

    public IncidenciaController(IncidenciaService incidenciaService) {
        this.incidenciaService = incidenciaService;
    }
    
    /**
     * Crear una nueva incidencia.
     * @param request
     * @return 
     */
    @PostMapping
    public ResponseEntity<IncidenciaResponse> createIncident(
                            @Valid @RequestBody CrearIncidenciaRequest request
                        ) {
        IncidenciaResponse response = incidenciaService.crear(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    
    /**
     * Listar todas las incidencias.
     * Permite filtrar opcionalmente por estado.
     * @param estado
     * @return 
     */
    @GetMapping
    public ResponseEntity<List<IncidenciaResponse>> listar(
                    @RequestParam(required = false) EstadoIncidencia estado
                ) {

        List<IncidenciaResponse> incidencias = incidenciaService.listar(estado);

        return ResponseEntity.ok(incidencias);
    }
            
    @PatchMapping("/{id}/estado")
    public ResponseEntity<IncidenciaResponse> changeState(
                                @PathVariable("id") long id, 
                                @Valid @RequestBody CambiarEstadoRequest request
                              ) {
        IncidenciaResponse response = incidenciaService.cambiarEstado(
                                                                        id, 
                                                                        request.estado()
                                                                      );
        
        return ResponseEntity.ok(response);
    }
}
