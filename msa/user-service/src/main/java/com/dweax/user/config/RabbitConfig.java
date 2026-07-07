package com.dweax.user.config;

import com.dweax.common.event.NotificationChannels;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * RabbitMQ publishing support for the welcome notification. Only the exchange is declared here
 * (idempotent) so publishing succeeds regardless of startup order; notification-service owns the
 * full queue/DLQ topology. The JSON converter is picked up by the auto-configured RabbitTemplate.
 */
@Configuration
public class RabbitConfig {

    @Bean
    public TopicExchange notificationExchange() {
        return new TopicExchange(NotificationChannels.EXCHANGE);
    }

    @Bean
    public MessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }
}
