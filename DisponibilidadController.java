package com.example.huellas.controller;

import com.example.huellas.service.CitaService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
public class DisponibilidadController {

    private final CitaService citaService;

    public DisponibilidadController(CitaService citaService) {
        this.citaService = citaService;
    }

    @GetMapping("/servicios/disponibilidad")
    public CitaService.Disponibilidad disponibilidad(
            @RequestParam String servicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha) {
        return citaService.disponibilidad(servicio, fecha);
    }
}