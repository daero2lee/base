package com.dweax.platform.common.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.hc.core5.http.HttpHost;
import org.opensearch.client.json.jackson.JacksonJsonpMapper;
import org.opensearch.client.opensearch.OpenSearchClient;
import org.opensearch.client.transport.OpenSearchTransport;
import org.opensearch.client.transport.httpclient5.ApacheHttpClient5TransportBuilder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.net.URI;

/**
 * Builds the OpenSearch java client over the Apache HttpClient5 transport, using the
 * Spring-configured {@link ObjectMapper} (JSR-310 aware) so {@code Instant} fields serialize
 * as ISO-8601 dates.
 */
@Configuration
public class OpenSearchConfig {

    private final String uris;
    private final ObjectMapper objectMapper;

    public OpenSearchConfig(@Value("${app.opensearch.uris}") String uris, ObjectMapper objectMapper) {
        this.uris = uris;
        this.objectMapper = objectMapper;
    }

    @Bean(destroyMethod = "close")
    public OpenSearchTransport openSearchTransport() {
        URI uri = URI.create(uris.split(",")[0].trim());
        HttpHost host = new HttpHost(uri.getScheme(), uri.getHost(), uri.getPort());
        return ApacheHttpClient5TransportBuilder.builder(host)
                .setMapper(new JacksonJsonpMapper(objectMapper))
                .build();
    }

    @Bean
    public OpenSearchClient openSearchClient(OpenSearchTransport transport) {
        return new OpenSearchClient(transport);
    }
}
