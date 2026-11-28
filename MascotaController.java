package com.example.huellas.controller;

import com.example.huellas.service.MascotaService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class MascotaController {

    private final MascotaService mascotaService;

    public MascotaController(MascotaService mascotaService) {
        this.mascotaService = mascotaService;
    }

    @GetMapping({"/"})
    public String index(Model model) {
        model.addAttribute("destacadas", this.mascotaService.listar().stream().limit(3L).collect(java.util.stream.Collectors.toList()));
        return "index";
    }

    @GetMapping({"/mascotas"})
    public String catalogo(Model model) {
        model.addAttribute("mascotas", this.mascotaService.listar());
        model.addAttribute("totalMascotas", this.mascotaService.contar());
        return "mascotas";
    }

    @GetMapping({"/detalle"})
    public String detalle(@RequestParam(required = false) String mascota, Model model) {
        model.addAttribute("mascota", this.mascotaService.buscarPorNombre(mascota));
        return "detalle";
    }

}