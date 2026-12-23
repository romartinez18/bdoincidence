package com.bdo.incidence.controllers;

import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.GetMapping;

@RestController
@RequestMapping(path = "/usuarios")
public class UsuarioController {
    
    @GetMapping("/{id}")
    public String getUser(@PathVariable("id") long id) {
        return "User Test";
    }
    
}
