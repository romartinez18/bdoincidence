package com.bdo.incidence.controllers;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(path = "/incidencias")
public class IncidentController {
        
    @GetMapping("/{id}")
    public String getIncident(@PathVariable("id") long id) {
        return "Incident Test";
    }
        
    @PatchMapping("/{id}/estado")
    public String changeState(@PathVariable("id") long id) {
        return "User Test";
    }
}
