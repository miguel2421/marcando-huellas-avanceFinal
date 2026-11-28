package com.example.huellas.service;

import com.example.huellas.modelo.Rol;
import com.example.huellas.modelo.Usuario;
import com.example.huellas.repository.RolRepository;
import com.example.huellas.repository.UsuarioRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@Transactional
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(UsuarioRepository usuarioRepository, RolRepository rolRepository,
                          PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.rolRepository = rolRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public Usuario registrar(Usuario usuario) {
        usuario.setIdUsuarios(null);
        if (usuario.getRol() == null) {
            Rol rol = rolRepository.findByNombreRol("USER")
                    .orElseThrow(() -> new IllegalStateException("No existe el rol USER"));
            usuario.setRol(rol);
        }
        usuario.setContrasena(passwordEncoder.encode(usuario.getContrasena()));
        return usuarioRepository.save(usuario);
    }

    @Transactional(readOnly = true)
    public boolean existeCorreo(String correo) {
        return usuarioRepository.existsByCorreoIgnoreCase(correo);
    }

    @Transactional(readOnly = true)
    public Usuario buscarPorCorreo(String correo) {
        return usuarioRepository.findByCorreoIgnoreCase(correo).orElse(null);
    }

    @Transactional(readOnly = true)
    public List<Usuario> listar() {
        return usuarioRepository.findAll();
    }

    @Transactional(readOnly = true)
    public int contar() {
        return (int) usuarioRepository.count();
    }

    @Transactional(readOnly = true)
    public Usuario buscarPorId(Integer id) {
        return usuarioRepository.findById(id).orElse(null);
    }

    @Transactional(readOnly = true)
    public List<Rol> listarRoles() {
        return rolRepository.findAll();
    }

    public Usuario agregar(Usuario usuario) {
        usuario.setIdUsuarios(null);
        usuario.setRol(rolRepository.findById(usuario.getRol().getIdRol())
                .orElseThrow(() -> new IllegalStateException("El rol seleccionado no existe")));
        usuario.setContrasena(passwordEncoder.encode(usuario.getContrasena()));
        return usuarioRepository.save(usuario);
    }

    public Usuario actualizar(Integer id, Usuario datos) {
        Usuario actual = usuarioRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado: " + id));
        actual.setNombres(datos.getNombres());
        actual.setApellidos(datos.getApellidos());
        actual.setCorreo(datos.getCorreo());
        actual.setTelefono(datos.getTelefono());
        if (datos.getContrasena() != null && !datos.getContrasena().isBlank()) {
            actual.setContrasena(passwordEncoder.encode(datos.getContrasena()));
        }
        actual.setRol(rolRepository.findById(datos.getRol().getIdRol())
                .orElseThrow(() -> new IllegalStateException("El rol seleccionado no existe")));
        return usuarioRepository.save(actual);
    }

    public void eliminar(Integer id) {
        usuarioRepository.deleteById(id);
    }
}