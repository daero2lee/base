package com.dweax.platform.common.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.connection.RedisSentinelConfiguration;
import org.springframework.data.redis.connection.RedisStandaloneConfiguration;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
import org.springframework.data.redis.listener.RedisMessageListenerContainer;

/**
 * Builds the Redis connection factory explicitly so the same code supports both infra
 * layouts: standalone (single infra) and sentinel (HA infra), selected by {@code app.redis.mode}.
 * Also exposes the pub/sub listener container that chat message fan-out registers onto.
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

    @Bean
    public RedisMessageListenerContainer redisMessageListenerContainer(
            RedisConnectionFactory connectionFactory) {
        RedisMessageListenerContainer container = new RedisMessageListenerContainer();
        container.setConnectionFactory(connectionFactory);
        return container;
    }
}
