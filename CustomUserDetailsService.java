package com.example.huellas.config;

import com.example.huellas.modelo.Usuario;
import com.example.huellas.repository.UsuarioRepository;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UsuarioRepository usuarioRepository;

    public CustomUserDetailsService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String correo) throws UsernameNotFoundException {
        Usuario usuario = usuarioRepository.findByCorreoIgnoreCase(correo)
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado: " + correo));
        return new User(usuario.getCorreo(), usuario.getContrasena(),
                List.of(new SimpleGrantedAuthority(authorityDe(usuario))));
    }

    public static String authorityDe(Usuario usuario) {
        boolean admin = usuario.getRol() != null && "ADMIN".equals(usuario.getRol().getNombreRol());
        return admin ? "ROLE_ADMIN" : "ROLE_USER";
    }
}
