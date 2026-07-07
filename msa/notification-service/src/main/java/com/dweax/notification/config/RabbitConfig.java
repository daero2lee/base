package com.dweax.notification.config;

import com.dweax.common.event.NotificationChannels;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.DefaultJackson2JavaTypeMapper;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Owns the notification messaging topology: a topic exchange feeding a durable work queue that
 * dead-letters failed deliveries to a companion DLX/DLQ pair. The JSON converter trusts the shared
 * event package so the {@code NotificationEvent} type header resolves on consume.
 */
@Configuration
public class RabbitConfig {

    @Bean
    public TopicExchange notificationExchange() {
        return new TopicExchange(NotificationChannels.EXCHANGE);
    }

    @Bean
    public TopicExchange notificationDlx() {
        return new TopicExchange(NotificationChannels.DLX);
    }

    @Bean
    public Queue notificationQueue() {
        return QueueBuilder.durable(NotificationChannels.QUEUE)
                .withArgument("x-dead-letter-exchange", NotificationChannels.DLX)
                .withArgument("x-dead-letter-routing-key", NotificationChannels.DLQ_ROUTING_KEY)
                .build();
    }

    @Bean
    public Queue notificationDeadLetterQueue() {
        return QueueBuilder.durable(NotificationChannels.DLQ).build();
    }

    @Bean
    public Binding notificationBinding() {
        return BindingBuilder.bind(notificationQueue())
                .to(notificationExchange())
                .with(NotificationChannels.ROUTING_KEY_PATTERN);
    }

    @Bean
    public Binding notificationDeadLetterBinding() {
        return BindingBuilder.bind(notificationDeadLetterQueue())
                .to(notificationDlx())
                .with(NotificationChannels.DLQ_ROUTING_KEY);
    }

    @Bean
    public MessageConverter jsonMessageConverter() {
        Jackson2JsonMessageConverter converter = new Jackson2JsonMessageConverter();
        DefaultJackson2JavaTypeMapper typeMapper = new DefaultJackson2JavaTypeMapper();
        typeMapper.setTrustedPackages("com.dweax.common.event");
        converter.setJavaTypeMapper(typeMapper);
        return converter;
    }
}
