package com.dweax.platform.search.service;

import com.dweax.platform.search.dto.UserActivityEvent;
import jakarta.annotation.PostConstruct;
import org.opensearch.client.opensearch.OpenSearchClient;
import org.opensearch.client.opensearch._types.query_dsl.Query;
import org.opensearch.client.opensearch.core.SearchResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.io.IOException;
import java.util.List;

/**
 * Indexes user-activity events into OpenSearch and serves match queries against them.
 * The backing index is created with an explicit mapping on startup if it does not yet exist.
 */
@Service
public class UserActivitySearchService {

    private static final Logger log = LoggerFactory.getLogger(UserActivitySearchService.class);

    private final OpenSearchClient client;
    private final String index;

    public UserActivitySearchService(OpenSearchClient client,
                                     @Value("${app.opensearch.user-activity-index}") String index) {
        this.client = client;
        this.index = index;
    }

    /** Creates the user-activity index with its mapping if it is not already present. */
    @PostConstruct
    public void ensureIndex() {
        try {
            boolean exists = client.indices().exists(e -> e.index(index)).value();
            if (exists) {
                return;
            }
            client.indices().create(c -> c
                    .index(index)
                    .mappings(m -> m
                            .properties("userId", p -> p.long_(l -> l))
                            .properties("email", p -> p.text(t -> t.fields("keyword", f -> f.keyword(k -> k))))
                            .properties("nickname", p -> p.text(t -> t))
                            .properties("action", p -> p.keyword(k -> k))
                            .properties("occurredAt", p -> p.date(d -> d))));
            log.info("Created OpenSearch index '{}'", index);
        } catch (IOException ex) {
            throw new IllegalStateException("Failed to ensure OpenSearch index '" + index + "'", ex);
        }
    }

    /** Indexes a single activity event, keyed by user id. */
    public void index(UserActivityEvent event) {
        try {
            client.index(i -> i
                    .index(index)
                    .id(String.valueOf(event.userId()))
                    .document(event));
        } catch (IOException ex) {
            throw new IllegalStateException("Failed to index user activity for user " + event.userId(), ex);
        }
    }

    /**
     * Searches activities. A blank query matches everything; otherwise a multi-match query is
     * run over the email, nickname and action fields.
     */
    public List<UserActivityEvent> search(String queryText) {
        Query query = StringUtils.hasText(queryText)
                ? Query.of(q -> q.multiMatch(mm -> mm.query(queryText).fields("email", "nickname", "action")))
                : Query.of(q -> q.matchAll(m -> m));
        try {
            SearchResponse<UserActivityEvent> response =
                    client.search(s -> s.index(index).query(query), UserActivityEvent.class);
            return response.hits().hits().stream()
                    .map(hit -> hit.source())
                    .filter(source -> source != null)
                    .toList();
        } catch (IOException ex) {
            throw new IllegalStateException("Failed to search user activities", ex);
        }
    }
}
