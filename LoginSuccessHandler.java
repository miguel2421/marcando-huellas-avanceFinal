package com.example.huellas.config;

import com.example.huellas.modelo.Usuario;
import com.example.huellas.service.UsuarioService;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.security.web.authentication.SavedRequestAwareAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * Se ejecuta cuando el login es correcto:
 *  - guarda el usuario en la sesión como "usuarioActivo" (las plantillas lo usan para mostrar el nombre);
 *  - ADMIN va al panel; USER vuelve a la página que quería visitar o al inicio.
 * La seguridad real la aplica Spring Security, no este atributo de sesión.
 */
@Component
public class LoginSuccessHandler implements AuthenticationSuccessHandler {

    private final UsuarioService usuarioService;
    private final SavedRequestAwareAuthenticationSuccessHandler paraAdmin = new SavedRequestAwareAuthenticationSuccessHandler();
    private final SavedRequestAwareAuthenticationSuccessHandler paraUsuario = new SavedRequestAwareAuthenticationSuccessHandler();

    public LoginSuccessHandler(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
        paraAdmin.setDefaultTargetUrl("/administracion");
        paraUsuario.setDefaultTargetUrl("/");
    }

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
                                        Authentication authentication) throws IOException, ServletException {
        Usuario usuario = usuarioService.buscarPorCorreo(authentication.getName());
        request.getSession().setAttribute("usuarioActivo", usuario);

        boolean admin = authentication.getAuthorities().stream()
                .anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()));
        (admin ? paraAdmin : paraUsuario).onAuthenticationSuccess(request, response, authentication);
    }
}
