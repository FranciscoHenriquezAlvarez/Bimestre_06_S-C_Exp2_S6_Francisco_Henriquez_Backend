package com.duoc.backend.security;

import io.jsonwebtoken.Jwts;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.core.GrantedAuthority;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.Collection;
import java.util.stream.Collectors;

import static com.duoc.backend.security.Constants.*;
@Configuration
public class JWTAuthenticationConfig {

    public String getJWTToken(String username, Collection<? extends GrantedAuthority> grantedAuthorities) {
        Map<String, Object> claims = new HashMap<>();
        claims.put(AUTHORITIES_CLAIM, grantedAuthorities.stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toList()));

        // Se agrega issuer y expiracion centralizada para que el token JWT se emita con metadatos verificables.
        return Jwts.builder()
                .claims()
                .add(claims)
                .subject(username)
                .issuer(ISSUER_INFO)
                .issuedAt(new Date(System.currentTimeMillis()))
                .expiration(new Date(System.currentTimeMillis() + TOKEN_EXPIRATION_TIME))
                .and()
                .signWith(getSigningKey(SUPER_SECRET_KEY))
                .compact();
    }

}
