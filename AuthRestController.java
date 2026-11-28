package com.example.huellas.api;

import com.example.huellas.api.ApiDtos.LoginRequest;
import com.example.huellas.api.ApiDtos.TokenResponse;
import com.example.huellas.config.JwtService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * POST /api/auth/login
 * Flujo: credenciales -> Spring Security (AuthenticationManager + BCrypt) -> JWT firmado -> cliente.
 */
@RestController
@RequestMapping("/api/auth")
public class AuthRestController {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthRestController(AuthenticationManager authenticationManager, JwtService jwtService) {
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        if (request == null || request.email() == null || request.password() == null) {
            return ResponseEntity.badRequest().body(new ApiDtos.ErrorDto("Envía email y password."));
        }
        // Si las credenciales son incorrectas lanza BadCredentialsException (lo atiende ApiExceptionHandler -> 401)
        Authentication auth = authenticationManager.authenticate(
                UsernamePasswordAuthenticationToken.unauthenticated(request.email(), request.password()));

        String rol = auth.getAuthorities().iterator().next().getAuthority();
        return ResponseEntity.ok(new TokenResponse(jwtService.generar(auth), "Bearer",
                jwtService.segundosDeVida(), rol));
    }
}
