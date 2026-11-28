package com.example.huellas;

import com.example.huellas.modelo.Usuario;
import com.example.huellas.repository.RolRepository;
import com.example.huellas.repository.UsuarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * 1) Convierte a BCrypt las contraseñas que estaban en texto plano (bases de datos antiguas).
 * 2) Crea un administrador y un cliente de prueba si todavía no existen.
 *    CAMBIA estas contraseñas antes de publicar el sistema.
 */
@Component
@Order(2)
public class CargaInicialUsuarios implements CommandLineRunner {

    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final PasswordEncoder passwordEncoder;

    public CargaInicialUsuarios(UsuarioRepository usuarioRepository, RolRepository rolRepository,
                                PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.rolRepository = rolRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        for (Usuario u : usuarioRepository.findAll()) {
            String clave = u.getContrasena();
            if (clave != null && !clave.startsWith("$2")) {
                u.setContrasena(passwordEncoder.encode(clave));
                usuarioRepository.save(u);
            }
        }
        crearSiNoExiste("Administrador", "Huellas", "admin@huellas.com", "Admin123", "ADMIN");
        crearSiNoExiste("Cliente", "Demo", "cliente@huellas.com", "Cliente123", "USER");
    }

    private void crearSiNoExiste(String nombres, String apellidos, String correo, String clave, String rol) {
        if (usuarioRepository.existsByCorreoIgnoreCase(correo)) {
            return;
        }
        Usuario u = new Usuario();
        u.setNombres(nombres);
        u.setApellidos(apellidos);
        u.setCorreo(correo);
        u.setContrasena(passwordEncoder.encode(clave));
        u.setRol(rolRepository.findByNombreRol(rol).orElseThrow());
        usuarioRepository.save(u);
    }
}
