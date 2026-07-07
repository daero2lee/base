package com.dweax.platform.search.dto;

import java.time.Instant;

/**
 * User lifecycle activity streamed over the Kafka {@code user-activity} topic and indexed
 * into OpenSearch. Also serves as the search result view.
 *
 * @param userId     the user the activity concerns
 * @param email      user email
 * @param nickname   user nickname
 * @param action     lifecycle action ({@code CREATED} or {@code UPDATED})
 * @param occurredAt when the activity happened
 */
public record UserActivityEvent(
        Long userId,
        String email,
        String nickname,
        String action,
        Instant occurredAt) {
}
