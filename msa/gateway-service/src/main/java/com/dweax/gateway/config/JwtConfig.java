package com.dweax.gateway.config;

import com.dweax.common.security.jwt.JwtParser;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Exposes the shared {@link JwtParser} the gateway uses to validate access tokens. */
@Configuration
public class JwtConfig {

    @Bean
    public JwtParser jwtParser(@Value("${app.jwt.secret}") String secret) {
        return new JwtParser(secret);
    }
}
