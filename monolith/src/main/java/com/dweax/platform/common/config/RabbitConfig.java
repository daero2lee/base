package com.dweax.platform.common.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Declares the notification messaging topology: a topic exchange feeding a work queue that
 * dead-letters failed deliveries to a companion DLX/DLQ pair. The JSON message converter is
 * picked up automatically by the auto-configured RabbitTemplate and listener container.
 */
@Configuration
public class RabbitConfig {

    public static final String EXCHANGE = "platform.notification";
    public static final String QUEUE = "notification.queue";
    public static final String ROUTING_KEY_PATTERN = "notification.#";

    public static final String DLX = "platform.notification.dlx";
    public static final String DLQ = "notification.queue.dlq";
    public static final String DLQ_ROUTING_KEY = "notification.dead";

    @Bean
    public TopicExchange notificationExchange() {
        return new TopicExchange(EXCHANGE);
    }

    @Bean
    public TopicExchange notificationDlx() {
        return new TopicExchange(DLX);
    }

    @Bean
    public Queue notificationQueue() {
        return QueueBuilder.durable(QUEUE)
                .withArgument("x-dead-letter-exchange", DLX)
                .withArgument("x-dead-letter-routing-key", DLQ_ROUTING_KEY)
                .build();
    }

    @Bean
    public Queue notificationDeadLetterQueue() {
        return QueueBuilder.durable(DLQ).build();
    }

    @Bean
    public Binding notificationBinding() {
        return BindingBuilder.bind(notificationQueue())
                .to(notificationExchange())
                .with(ROUTING_KEY_PATTERN);
    }

    @Bean
    public Binding notificationDeadLetterBinding() {
        return BindingBuilder.bind(notificationDeadLetterQueue())
                .to(notificationDlx())
                .with(DLQ_ROUTING_KEY);
    }

    @Bean
    public MessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }
}
