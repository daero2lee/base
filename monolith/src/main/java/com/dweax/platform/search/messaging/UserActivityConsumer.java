package com.dweax.platform.search.messaging;

import com.dweax.platform.common.config.KafkaConfig;
import com.dweax.platform.search.dto.UserActivityEvent;
import com.dweax.platform.search.service.UserActivitySearchService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

/** Consumes user-activity events from Kafka and indexes them into OpenSearch. */
@Component
public class UserActivityConsumer {

    private final UserActivitySearchService searchService;

    public UserActivityConsumer(UserActivitySearchService searchService) {
        this.searchService = searchService;
    }

    @KafkaListener(topics = KafkaConfig.USER_ACTIVITY_TOPIC)
    public void onEvent(UserActivityEvent event) {
        searchService.index(event);
    }
}
