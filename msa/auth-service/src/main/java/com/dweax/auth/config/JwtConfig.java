package com.dweax.auth.config;

import com.dweax.auth.jwt.JwtProperties;
import com.dweax.common.security.jwt.JwtParser;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Exposes the shared {@link JwtParser} built from the configured signing secret. */
@Configuration
public class JwtConfig {

    @Bean
    public JwtParser jwtParser(JwtProperties properties) {
        return new JwtParser(properties.secret());
    }
}
