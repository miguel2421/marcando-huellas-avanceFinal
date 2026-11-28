package com.example.huellas.controller;
import com.example.huellas.modelo.Usuario;
import com.example.huellas.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping("/registro")
    public String formularioRegistro(Model model) {
        model.addAttribute("usuario", new Usuario());
        model.addAttribute("registrado", false);
        return "registro";
    }

    @PostMapping("/registro/guardar")
    public String registrar(@Valid @ModelAttribute("usuario") Usuario usuario,
                            BindingResult resultado, Model model) {
        model.addAttribute("registrado", false);

        if (resultado.hasErrors()) {
            return "registro";
        }
        if (usuarioService.existeCorreo(usuario.getCorreo())) {
            model.addAttribute("error", "Ya existe una cuenta registrada con ese correo.");
            return "registro";
        }
        usuarioService.registrar(usuario);
        model.addAttribute("registrado", true);
        model.addAttribute("usuario", new Usuario());
        return "registro";
    }

    /**
     * Muestra el formulario de login. El POST a /sesion/entrar y el logout (/cerrar-sesion)
     * los procesa Spring Security (ver SecurityConfig), por eso no hay métodos para ellos aquí.
     */
    @GetMapping("/sesion")
    public String formularioSesion(@RequestParam(required = false) String error, Model model) {
        if (error != null) {
            model.addAttribute("error", "El correo o la contraseña son incorrectos.");
        }
        model.addAttribute("usuario", new Usuario());
        model.addAttribute("exito", false);
        return "sesion";
    }

    @GetMapping("/acceso-denegado")
    public String accesoDenegado() {
        return "acceso-denegado";
    }
}
