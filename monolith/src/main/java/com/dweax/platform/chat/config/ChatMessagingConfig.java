package com.dweax.platform.chat.config;

import com.dweax.platform.chat.messaging.RedisChatPublisher;
import com.dweax.platform.chat.messaging.RedisChatSubscriber;
import jakarta.annotation.PostConstruct;
import org.springframework.data.redis.listener.PatternTopic;
import org.springframework.data.redis.listener.RedisMessageListenerContainer;
import org.springframework.stereotype.Component;

/** Subscribes the Redis chat subscriber to the per-room channel pattern on startup. */
@Component
public class ChatMessagingConfig {

    private final RedisMessageListenerContainer container;
    private final RedisChatSubscriber subscriber;

    public ChatMessagingConfig(RedisMessageListenerContainer container, RedisChatSubscriber subscriber) {
        this.container = container;
        this.subscriber = subscriber;
    }

    @PostConstruct
    public void registerSubscriber() {
        container.addMessageListener(subscriber, new PatternTopic(RedisChatPublisher.CHANNEL_PATTERN));
    }
}
