package com.example.huellas.controller;

import com.example.huellas.modelo.Usuario;
import com.example.huellas.service.SolicitudAdopcionService;
import com.example.huellas.service.UsuarioService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class SolicitudAdopcionController {

    private final SolicitudAdopcionService solicitudAdopcionService;
    private final UsuarioService usuarioService;

    public SolicitudAdopcionController(SolicitudAdopcionService solicitudAdopcionService,
                                       UsuarioService usuarioService) {
        this.solicitudAdopcionService = solicitudAdopcionService;
        this.usuarioService = usuarioService;
    }

    /** /solicitudes/** exige USER o ADMIN en SecurityConfig, así que aquí siempre hay un usuario autenticado. */
    @PostMapping("/solicitudes/enviar")
    public String enviar(@RequestParam String mascotaNombre,
                         Authentication auth,
                         RedirectAttributes redirectAttributes) {
        Usuario usuario = usuarioService.buscarPorCorreo(auth.getName());
        solicitudAdopcionService.registrar(usuario, mascotaNombre);
        redirectAttributes.addFlashAttribute("solicitudEnviada", true);
        redirectAttributes.addFlashAttribute("mascotaSolicitada", mascotaNombre);
        return "redirect:/mascotas";
    }
}
