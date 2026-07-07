package com.dweax.auth.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.connection.RedisSentinelConfiguration;
import org.springframework.data.redis.connection.RedisStandaloneConfiguration;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;

/**
 * Builds the Redis connection factory explicitly so the same code supports both infra layouts:
 * standalone (single infra) and sentinel (HA infra), selected by {@code app.redis.mode}.
 */
@Configuration
public class RedisConfig {

    private final AppRedisProperties properties;

    public RedisConfig(AppRedisProperties properties) {
        this.properties = properties;
    }

    @Bean
    public RedisConnectionFactory redisConnectionFactory() {
        if (properties.isSentinel()) {
            RedisSentinelConfiguration sentinelConfig = new RedisSentinelConfiguration();
            sentinelConfig.master(properties.sentinel().master());
            for (String node : properties.sentinel().nodes()) {
                String[] parts = node.split(":");
                sentinelConfig.sentinel(parts[0].trim(), Integer.parseInt(parts[1].trim()));
            }
            return new LettuceConnectionFactory(sentinelConfig);
        }
        return new LettuceConnectionFactory(
                new RedisStandaloneConfiguration(properties.host(), properties.port()));
    }
}
