package com.example.huellas.api;

import com.example.huellas.api.ApiDtos.ServicioDto;
import com.example.huellas.service.ServicioService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** GET /api/servicios  (requiere token válido de USER o ADMIN) */
@RestController
@RequestMapping("/api/servicios")
public class ServicioRestController {

    private final ServicioService servicioService;

    public ServicioRestController(ServicioService servicioService) {
        this.servicioService = servicioService;
    }

    @GetMapping
    public List<ServicioDto> listar() {
        return servicioService.listar().stream().map(ServicioDto::de).toList();
    }
}
