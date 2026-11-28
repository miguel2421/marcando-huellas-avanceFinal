package com.example.huellas.controller;

import com.example.huellas.modelo.Mascota;
import com.example.huellas.modelo.Servicio;
import com.example.huellas.modelo.Usuario;
import com.example.huellas.repository.ContactoRepository;
import com.example.huellas.service.CategoriaService;
import com.example.huellas.service.CitaService;
import com.example.huellas.service.MascotaService;
import com.example.huellas.service.ServicioService;
import com.example.huellas.service.SolicitudAdopcionService;
import com.example.huellas.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/administracion")
public class AdminController {

    private final MascotaService mascotaService;
    private final UsuarioService usuarioService;
    private final SolicitudAdopcionService solicitudAdopcionService;
    private final CitaService citaService;
    private final ContactoRepository contactoRepository;
    private final ServicioService servicioService;
    private final CategoriaService categoriaService;

    public AdminController(MascotaService mascotaService,
                           UsuarioService usuarioService,
                           SolicitudAdopcionService solicitudAdopcionService,
                           CitaService citaService,
                           ContactoRepository contactoRepository,
                           ServicioService servicioService,
                           CategoriaService categoriaService) {
        this.mascotaService = mascotaService;
        this.usuarioService = usuarioService;
        this.solicitudAdopcionService = solicitudAdopcionService;
        this.citaService = citaService;
        this.contactoRepository = contactoRepository;
        this.servicioService = servicioService;
        this.categoriaService = categoriaService;
    }

    @GetMapping
    public String panel(Model model) {
        cargarPanel(model);
        if (!model.containsAttribute("mascota")) {
            model.addAttribute("mascota", new Mascota());
        }
        return "administracion";
    }

    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Integer id, Model model, RedirectAttributes redirect) {
        Mascota mascota = mascotaService.buscarPorId(id);
        if (mascota == null) {
            redirect.addFlashAttribute("error", "La mascota no existe.");
            return "redirect:/administracion";
        }
        cargarPanel(model);
        model.addAttribute("mascota", mascota);
        model.addAttribute("abrirModal", true);
        return "administracion";
    }

    @PostMapping("/guardar")
    public String guardar(@Valid @ModelAttribute("mascota") Mascota mascota,
                          BindingResult resultado,
                          Model model,
                          RedirectAttributes redirect) {
        if (resultado.hasErrors()) {
            cargarPanel(model);
            model.addAttribute("abrirModal", true);
            return "administracion";
        }
        if (mascota.getIdMascota() == null) {
            mascotaService.agregar(mascota);
            redirect.addFlashAttribute("mensaje", "Mascota registrada correctamente.");
        } else {
            mascotaService.actualizar(mascota.getIdMascota(), mascota);
            redirect.addFlashAttribute("mensaje", "Mascota actualizada correctamente.");
        }
        return "redirect:/administracion";
    }

    @PostMapping("/eliminar/{id}")
    public String eliminar(@PathVariable Integer id, RedirectAttributes redirect) {
        try {
            mascotaService.eliminar(id);
            redirect.addFlashAttribute("mensaje", "Mascota eliminada.");
        } catch (DataIntegrityViolationException e) {
            redirect.addFlashAttribute("error",
                    "No se puede eliminar: la mascota tiene solicitudes de adopción asociadas.");
        }
        return "redirect:/administracion";
    }

    @GetMapping("/usuarios/editar/{id}")
    public String editarUsuario(@PathVariable Integer id, Model model, RedirectAttributes redirect) {
        Usuario usuario = usuarioService.buscarPorId(id);
        if (usuario == null) {
            redirect.addFlashAttribute("error", "El usuario no existe.");
            return "redirect:/administracion";
        }
        cargarPanel(model);
        usuario.setContrasena("");
        model.addAttribute("usuario", usuario);
        model.addAttribute("abrirModalUsuario", true);
        return "administracion";
    }

    @PostMapping("/usuarios/guardar")
    public String guardarUsuario(@Valid @ModelAttribute("usuario") Usuario usuario,
                                 BindingResult resultado,
                                 Model model,
                                 RedirectAttributes redirect) {
        boolean editando = usuario.getIdUsuarios() != null;
        boolean sinContrasena = editando
                && (usuario.getContrasena() == null || usuario.getContrasena().isBlank());
        // Al editar, la contraseña puede quedar vacía para conservar la actual.
        boolean hayErrores = sinContrasena
                ? resultado.getErrorCount() > resultado.getFieldErrorCount("contrasena")
                : resultado.hasErrors();

        if (!hayErrores) {
            Usuario existente = usuarioService.buscarPorCorreo(usuario.getCorreo());
            if (existente != null && !existente.getIdUsuarios().equals(usuario.getIdUsuarios())) {
                resultado.rejectValue("correo", "correo.duplicado",
                        "Ya existe una cuenta registrada con ese correo.");
                hayErrores = true;
            }
        }
        if (hayErrores) {
            cargarPanel(model);
            model.addAttribute("abrirModalUsuario", true);
            return "administracion";
        }
        if (!editando) {
            usuarioService.agregar(usuario);
            redirect.addFlashAttribute("mensaje", "Usuario registrado correctamente.");
        } else {
            usuarioService.actualizar(usuario.getIdUsuarios(), usuario);
            redirect.addFlashAttribute("mensaje", "Usuario actualizado correctamente.");
        }
        return "redirect:/administracion";
    }

    @PostMapping("/usuarios/eliminar/{id}")
    public String eliminarUsuario(@PathVariable Integer id, RedirectAttributes redirect) {
        try {
            usuarioService.eliminar(id);
            redirect.addFlashAttribute("mensaje", "Usuario eliminado.");
        } catch (DataIntegrityViolationException e) {
            redirect.addFlashAttribute("error",
                    "No se puede eliminar: el usuario tiene solicitudes de adopción o citas asociadas.");
        }
        return "redirect:/administracion";
    }

    @GetMapping("/servicios/editar/{id}")
    public String editarServicio(@PathVariable Integer id, Model model, RedirectAttributes redirect) {
        Servicio servicio = servicioService.buscarPorId(id);
        if (servicio == null) {
            redirect.addFlashAttribute("error", "El servicio no existe.");
            return "redirect:/administracion";
        }
        cargarPanel(model);
        model.addAttribute("servicio", servicio);
        model.addAttribute("abrirModalServicio", true);
        return "administracion";
    }

    @PostMapping("/servicios/guardar")
    public String guardarServicio(@Valid @ModelAttribute("servicio") Servicio servicio,
                                  BindingResult resultado,
                                  Model model,
                                  RedirectAttributes redirect) {
        // Si el precio no es un número o incumple las reglas numéricas, se vuelve a mostrar el formulario con sus errores.
        if (resultado.hasErrors()) {
            cargarPanel(model);
            model.addAttribute("abrirModalServicio", true);
            return "administracion";
        }
        if (servicio.getIdServicio() == null) {
            servicioService.agregar(servicio);
            redirect.addFlashAttribute("mensaje", "Servicio registrado correctamente.");
        } else {
            servicioService.actualizar(servicio.getIdServicio(), servicio);
            redirect.addFlashAttribute("mensaje", "Servicio actualizado correctamente.");
        }
        return "redirect:/administracion";
    }

    @PostMapping("/servicios/eliminar/{id}")
    public String eliminarServicio(@PathVariable Integer id, RedirectAttributes redirect) {
        try {
            servicioService.eliminar(id);
            redirect.addFlashAttribute("mensaje", "Servicio eliminado.");
        } catch (DataIntegrityViolationException e) {
            redirect.addFlashAttribute("error",
                    "No se puede eliminar: el servicio tiene citas asociadas.");
        }
        return "redirect:/administracion";
    }

    private void cargarPanel(Model model) {
        if (!model.containsAttribute("mascota")) {
            model.addAttribute("mascota", new Mascota());
        }
        if (!model.containsAttribute("usuario")) {
            model.addAttribute("usuario", new Usuario());
        }
        if (!model.containsAttribute("servicio")) {
            model.addAttribute("servicio", new Servicio());
        }
        model.addAttribute("servicios", servicioService.listar());
        model.addAttribute("categorias", categoriaService.listar());
        model.addAttribute("usuarios", usuarioService.listar());
        model.addAttribute("roles", usuarioService.listarRoles());
        model.addAttribute("mascotas", mascotaService.listar());
        model.addAttribute("totalMascotas", mascotaService.contar());
        model.addAttribute("totalUsuarios", usuarioService.contar());
        model.addAttribute("solicitudes", solicitudAdopcionService.listar());
        model.addAttribute("totalSolicitudes", solicitudAdopcionService.contar());
        model.addAttribute("totalServiciosSolicitados", citaService.contar());
        model.addAttribute("mensajes", contactoRepository.findAllByOrderByFechaEnvioDesc());
        model.addAttribute("totalMensajes", contactoRepository.count());
    }
}