package com.example.huellas.controller;

import com.example.huellas.service.ServicioService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

/** Catálogo público de servicios. Reservar (POST /reservas/crear) exige iniciar sesión. */
@Controller
@RequestMapping("/servicios")
public class PaginaController {

    private final ServicioService servicioService;

    public PaginaController(ServicioService servicioService) {
        this.servicioService = servicioService;
    }

    @GetMapping
    public String servicios(Model model) {
        model.addAttribute("servicios", servicioService.listar());
        return "servicios";
    }
}
