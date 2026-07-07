package com.dweax.chat.config;

import com.dweax.common.security.jwt.JwtParser;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Exposes the shared {@link JwtParser} used to authenticate the STOMP CONNECT frame. */
@Configuration
public class JwtConfig {

    @Bean
    public JwtParser jwtParser(@Value("${app.jwt.secret}") String secret) {
        return new JwtParser(secret);
    }
}
