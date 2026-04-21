package com.duoc.backend.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import jakarta.servlet.ServletException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import javax.crypto.SecretKey;
import java.io.IOException;
import java.util.List;

import static com.duoc.backend.security.Constants.AUTHORITIES_CLAIM;
import static com.duoc.backend.security.Constants.HEADER_AUTHORIZACION_KEY;
import static com.duoc.backend.security.Constants.ISSUER_INFO;
import static com.duoc.backend.security.Constants.SUPER_SECRET_KEY;
import static com.duoc.backend.security.Constants.TOKEN_BEARER_PREFIX;
import static com.duoc.backend.security.Constants.getSigningKey;
import static org.assertj.core.api.Assertions.assertThat;

class JwtComponentsUnitTest {

    private final JWTAuthenticationConfig jwtAuthenticationConfig = new JWTAuthenticationConfig();
    private final JWTAuthorizationFilter jwtAuthorizationFilter = new JWTAuthorizationFilter();

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void tokenGeneradoDebeContenerClaimsEsperados() {
        String token = jwtAuthenticationConfig.getJWTToken("admin", List.of(new SimpleGrantedAuthority("ROLE_USER")));

        Claims claims = Jwts.parser()
                .requireIssuer(ISSUER_INFO)
                .verifyWith((SecretKey) getSigningKey(SUPER_SECRET_KEY))
                .build()
                .parseSignedClaims(token)
                .getPayload();

        assertThat(claims.getSubject()).isEqualTo("admin");
        assertThat(claims.getIssuer()).isEqualTo(ISSUER_INFO);
        assertThat((List<?>) claims.get(AUTHORITIES_CLAIM)).anySatisfy(authority -> assertThat(authority).isEqualTo("ROLE_USER"));
        assertThat(claims.getExpiration()).isAfter(claims.getIssuedAt());
    }

    @Test
    void filtroDebeAutenticarTokenValido() throws ServletException, IOException {
        String token = jwtAuthenticationConfig.getJWTToken("admin", List.of(new SimpleGrantedAuthority("ROLE_USER")));

        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader(HEADER_AUTHORIZACION_KEY, TOKEN_BEARER_PREFIX + token);
        MockHttpServletResponse response = new MockHttpServletResponse();

        jwtAuthorizationFilter.doFilterInternal(request, response, new MockFilterChain());

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        assertThat(authentication).isNotNull();
        assertThat(authentication.getName()).isEqualTo("admin");
        assertThat(authentication.getAuthorities()).extracting("authority").contains("ROLE_USER");
    }

    @Test
    void filtroDebeRechazarTokenAlterado() throws ServletException, IOException {
        String token = jwtAuthenticationConfig.getJWTToken("admin", List.of(new SimpleGrantedAuthority("ROLE_USER"))) + "alterado";

        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader(HEADER_AUTHORIZACION_KEY, TOKEN_BEARER_PREFIX + token);
        MockHttpServletResponse response = new MockHttpServletResponse();

        jwtAuthorizationFilter.doFilterInternal(request, response, new MockFilterChain());

        assertThat(response.getStatus()).isEqualTo(401);
        assertThat(response.getContentAsString()).contains("\"error\":\"No autorizado\"");
        assertThat(response.getContentAsString()).contains("Token JWT invalido o expirado");
        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
    }
}
