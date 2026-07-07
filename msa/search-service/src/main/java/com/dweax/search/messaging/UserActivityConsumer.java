package com.dweax.search.messaging;

import com.dweax.common.event.Topics;
import com.dweax.common.event.UserActivityEvent;
import com.dweax.search.service.UserActivitySearchService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

/** Consumes {@code user-activity} events from Kafka and indexes them into OpenSearch. */
@Component
public class UserActivityConsumer {

    private final UserActivitySearchService searchService;

    public UserActivityConsumer(UserActivitySearchService searchService) {
        this.searchService = searchService;
    }

    @KafkaListener(topics = Topics.USER_ACTIVITY)
    public void onEvent(UserActivityEvent event) {
        searchService.index(event);
    }
}
