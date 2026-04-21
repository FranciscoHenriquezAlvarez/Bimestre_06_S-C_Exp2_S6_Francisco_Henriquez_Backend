package com.duoc.backend.controller;

import com.duoc.backend.dto.request.LoginRequest;
import com.duoc.backend.dto.response.LoginResponse;
import com.duoc.backend.security.JWTAuthenticationConfig;
import com.duoc.backend.security.MyUserDetailsService;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import static com.duoc.backend.security.Constants.LOGIN_URL;

@RestController
public class LoginController {

    private final JWTAuthenticationConfig jwtAuthtenticationConfig;
    private final MyUserDetailsService userDetailsService;
    private final PasswordEncoder passwordEncoder;

    public LoginController(JWTAuthenticationConfig jwtAuthtenticationConfig,
                           MyUserDetailsService userDetailsService,
                           PasswordEncoder passwordEncoder) {
        this.jwtAuthtenticationConfig = jwtAuthtenticationConfig;
        this.userDetailsService = userDetailsService;
        this.passwordEncoder = passwordEncoder;
    }

    @PostMapping(LOGIN_URL)
    public LoginResponse login(@RequestBody LoginRequest loginRequest) {
        // Login deja de usar la entidad User para desacoplar la autenticacion del modelo persistente.
        final UserDetails userDetails = userDetailsService.loadUserByUsername(loginRequest.getUsername());

        // Verificacion con BCrypt
        if (!passwordEncoder.matches(loginRequest.getPassword(), userDetails.getPassword())) {
            throw new BadCredentialsException("Credenciales invalidas");
        }

        // Login a JSON para facilitar la integracion con el frontend y mantener el contrato JWT claro.
        String token = jwtAuthtenticationConfig.getJWTToken(userDetails.getUsername(), userDetails.getAuthorities());
        return new LoginResponse(token, "Bearer", userDetails.getUsername());
    }
}
