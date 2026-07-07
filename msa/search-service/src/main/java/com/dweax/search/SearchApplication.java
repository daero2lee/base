package com.dweax.search;

import com.dweax.common.exception.GlobalExceptionHandler;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Import;

/**
 * Search service: consumes {@code user-activity} events from Kafka, indexes them into OpenSearch
 * and serves a search API behind the gateway.
 */
@SpringBootApplication
@Import(GlobalExceptionHandler.class)
public class SearchApplication {

    public static void main(String[] args) {
        SpringApplication.run(SearchApplication.class, args);
    }
}
