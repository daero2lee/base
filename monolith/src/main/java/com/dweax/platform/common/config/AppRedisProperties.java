package com.dweax.platform.common.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;

/**
 * Redis connection settings bound from {@code app.redis.*}. Kept separate from Spring Boot's
 * own {@code spring.data.redis} so the connection factory can be built explicitly and switch
 * between the single (standalone) and HA (sentinel) infra layouts without code changes.
 *
 * @param mode     {@code standalone} or {@code sentinel}
 * @param host     standalone host
 * @param port     standalone port
 * @param sentinel sentinel settings (used when {@code mode == sentinel})
 */
@ConfigurationProperties(prefix = "app.redis")
public record AppRedisProperties(String mode, String host, int port, Sentinel sentinel) {

    /**
     * @param master master name registered with the sentinels (e.g. {@code platform-master})
     * @param nodes  {@code host:port} sentinel addresses
     */
    public record Sentinel(String master, List<String> nodes) {
    }

    public boolean isSentinel() {
        return "sentinel".equalsIgnoreCase(mode);
    }
}
