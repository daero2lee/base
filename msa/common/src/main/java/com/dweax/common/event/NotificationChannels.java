package com.dweax.common.event;

/**
 * RabbitMQ topology names for the notification stream, shared between the publishers (user, chat)
 * and the consumer (notification-service, which declares the topology).
 */
public final class NotificationChannels {

    public static final String EXCHANGE = "platform.notification";
    public static final String QUEUE = "notification.queue";
    public static final String ROUTING_KEY_PATTERN = "notification.#";

    public static final String DLX = "platform.notification.dlx";
    public static final String DLQ = "notification.queue.dlq";
    public static final String DLQ_ROUTING_KEY = "notification.dead";

    public static final String ROUTING_KEY_USER = "notification.user";
    public static final String ROUTING_KEY_CHAT = "notification.chat";

    private NotificationChannels() {
    }

    /** Routing key for a notification event, derived from its type. */
    public static String routingKey(NotificationType type) {
        return switch (type) {
            case USER_SIGNUP -> ROUTING_KEY_USER;
            case CHAT_MESSAGE -> ROUTING_KEY_CHAT;
        };
    }
}
