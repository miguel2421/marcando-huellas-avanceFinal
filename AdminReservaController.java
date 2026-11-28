package com.example.huellas.controller;

import com.example.huellas.service.CitaService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/administracion/reservas")
public class AdminReservaController {

    private static final List<String> ESTADOS = List.of("Pendiente", "Confirmada", "Atendida", "Cancelada");

    private final CitaService citaService;

    public AdminReservaController(CitaService citaService) {
        this.citaService = citaService;
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("reservas", citaService.listarTodasOrdenadas());
        model.addAttribute("estados", ESTADOS);
        return "administracion-reservas";
    }

    @PostMapping("/estado")
    public String cambiarEstado(@RequestParam Integer id, @RequestParam String estado, RedirectAttributes redirect) {
        if (!ESTADOS.contains(estado)) {
            redirect.addFlashAttribute("error", "Estado no válido.");
        } else {
            citaService.cambiarEstado(id, estado);
            redirect.addFlashAttribute("mensaje", "Estado de la reserva actualizado.");
        }
        return "redirect:/administracion/reservas";
    }

    @PostMapping("/eliminar/{id}")
    public String eliminar(@PathVariable Integer id, RedirectAttributes redirect) {
        citaService.eliminar(id);
        redirect.addFlashAttribute("mensaje", "Reserva eliminada.");
        return "redirect:/administracion/reservas";
    }
}
