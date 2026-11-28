package com.example.huellas.controller;

import com.example.huellas.modelo.Usuario;
import com.example.huellas.service.CitaService;
import com.example.huellas.service.UsuarioService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * /reservas/** -> USER y ADMIN (lo exige SecurityConfig).
 * Cada usuario solo ve y cancela SUS reservas; el ADMIN ve todas en /administracion/reservas.
 */
@Controller
@RequestMapping("/reservas")
public class ReservaController {

    private final CitaService citaService;
    private final UsuarioService usuarioService;

    public ReservaController(CitaService citaService, UsuarioService usuarioService) {
        this.citaService = citaService;
        this.usuarioService = usuarioService;
    }

    @GetMapping
    public String misReservas(Authentication auth, Model model) {
        model.addAttribute("reservas", citaService.listarPorCorreo(auth.getName()));
        return "reservas";
    }

    @PostMapping("/crear")
    public String crear(@RequestParam String servicioNombre,
                        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha,
                        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.TIME) LocalTime hora,
                        Authentication auth,
                        RedirectAttributes redirect) {
        if (fecha.isBefore(LocalDate.now())) {
            redirect.addFlashAttribute("errorReserva", "La fecha no puede ser anterior a hoy.");
            return "redirect:/servicios";
        }
        Usuario usuario = usuarioService.buscarPorCorreo(auth.getName());
        try {
            citaService.reservarServicio(usuario, servicioNombre, fecha, hora);
        } catch (IllegalArgumentException e) {
            redirect.addFlashAttribute("errorReserva", e.getMessage());
            return "redirect:/servicios";
        }
        redirect.addFlashAttribute("reservaEnviada", true);
        redirect.addFlashAttribute("servicioReservado", servicioNombre);
        redirect.addFlashAttribute("fechaReservada", fecha);
        return "redirect:/servicios";
    }

    @PostMapping("/cancelar/{id}")
    public String cancelar(@PathVariable Integer id, Authentication auth, RedirectAttributes redirect) {
        boolean admin = auth.getAuthorities().stream().anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()));
        try {
            citaService.cancelar(id, auth.getName(), admin);
            redirect.addFlashAttribute("mensaje", "Reserva cancelada.");
        } catch (IllegalArgumentException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/reservas";
    }
}
