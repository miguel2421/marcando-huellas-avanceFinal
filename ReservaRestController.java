package com.example.huellas.api;

import com.example.huellas.api.ApiDtos.ReservaDto;
import com.example.huellas.api.ApiDtos.ReservaRequest;
import com.example.huellas.modelo.Cita;
import com.example.huellas.modelo.Usuario;
import com.example.huellas.service.CitaService;
import com.example.huellas.service.UsuarioService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * GET  /api/reservas -> USER: solo las suyas | ADMIN: todas
 * POST /api/reservas -> crea una reserva para el usuario del token
 * El usuario sale del token (Authentication), nunca del cuerpo de la petición.
 */
@RestController
@RequestMapping("/api/reservas")
public class ReservaRestController {

    private final CitaService citaService;
    private final UsuarioService usuarioService;

    public ReservaRestController(CitaService citaService, UsuarioService usuarioService) {
        this.citaService = citaService;
        this.usuarioService = usuarioService;
    }

    @GetMapping
    public List<ReservaDto> listar(Authentication auth) {
        boolean admin = auth.getAuthorities().stream().anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()));
        List<Cita> citas = admin ? citaService.listarTodasOrdenadas() : citaService.listarPorCorreo(auth.getName());
        return citas.stream().map(ReservaDto::de).toList();
    }

    @PostMapping
    public ResponseEntity<ReservaDto> crear(@RequestBody ReservaRequest request, Authentication auth) {
        if (request == null || request.servicio() == null || request.fecha() == null) {
            throw new IllegalArgumentException("Envía servicio y fecha (y hora si el servicio la requiere).");
        }
        Usuario usuario = usuarioService.buscarPorCorreo(auth.getName());
        Cita cita = citaService.reservarServicio(usuario, request.servicio(), request.fecha(), request.hora());
        return ResponseEntity.status(HttpStatus.CREATED).body(ReservaDto.de(cita));
    }
}
