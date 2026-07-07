package com.dweax.gateway.filter;

import com.dweax.common.exception.BusinessException;
import com.dweax.common.exception.ErrorCode;
import com.dweax.common.response.ApiResponse;
import com.dweax.common.security.HeaderNames;
import com.dweax.common.security.jwt.JwtParser;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.jsonwebtoken.Claims;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * Global gateway filter that enforces authentication. On every request it strips any client-supplied
 * identity headers (so they cannot be spoofed). For protected routes it then requires a valid access
 * token: on success it injects the {@code X-User-*} identity headers the downstream services trust;
 * on failure it short-circuits with a uniform 401. Public routes (auth, the OAuth2 flow, the chat
 * WebSocket handshake, health and the static test page) skip token validation.
 */
@Component
public class JwtAuthenticationFilter implements GlobalFilter, Ordered {

    private static final String BEARER_PREFIX = "Bearer ";

    private static final List<String> PUBLIC_PATTERNS = List.of(
            "/api/auth/**",
            "/oauth2/**",
            "/login/**",
            "/ws/**",
            "/actuator/health",
            "/actuator/health/**",
            "/chat.html",
            "/favicon.ico");

    private final AntPathMatcher pathMatcher = new AntPathMatcher();
    private final JwtParser jwtParser;
    private final ObjectMapper objectMapper;

    public JwtAuthenticationFilter(JwtParser jwtParser, ObjectMapper objectMapper) {
        this.jwtParser = jwtParser;
        this.objectMapper = objectMapper;
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        String path = request.getPath().value();

        // Never trust inbound identity headers — strip them regardless of the outcome.
        ServerHttpRequest.Builder mutated = request.mutate();
        mutated.headers(headers -> {
            headers.remove(HeaderNames.USER_ID);
            headers.remove(HeaderNames.USER_EMAIL);
            headers.remove(HeaderNames.USER_ROLE);
        });

        if (isPublic(path)) {
            return chain.filter(exchange.mutate().request(mutated.build()).build());
        }

        String token = resolveToken(request);
        if (token == null) {
            return unauthorized(exchange);
        }
        try {
            Claims claims = jwtParser.parse(token);
            if (!jwtParser.isAccessToken(claims)) {
                return unauthorized(exchange);
            }
            mutated.headers(headers -> injectIdentity(headers, claims));
            return chain.filter(exchange.mutate().request(mutated.build()).build());
        } catch (BusinessException ex) {
            return unauthorized(exchange);
        }
    }

    private void injectIdentity(HttpHeaders headers, Claims claims) {
        headers.set(HeaderNames.USER_ID, String.valueOf(jwtParser.getUserId(claims)));
        String email = jwtParser.getEmail(claims);
        if (email != null) {
            headers.set(HeaderNames.USER_EMAIL, email);
        }
        String role = jwtParser.getRole(claims);
        if (role != null) {
            headers.set(HeaderNames.USER_ROLE, role);
        }
    }

    private boolean isPublic(String path) {
        return PUBLIC_PATTERNS.stream().anyMatch(pattern -> pathMatcher.match(pattern, path));
    }

    private String resolveToken(ServerHttpRequest request) {
        String header = request.getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
        if (StringUtils.hasText(header) && header.startsWith(BEARER_PREFIX)) {
            return header.substring(BEARER_PREFIX.length());
        }
        return null;
    }

    private Mono<Void> unauthorized(ServerWebExchange exchange) {
        ServerHttpResponse response = exchange.getResponse();
        response.setStatusCode(HttpStatus.UNAUTHORIZED);
        response.getHeaders().setContentType(MediaType.APPLICATION_JSON);
        ApiResponse<Void> body = ApiResponse.error(
                ErrorCode.UNAUTHORIZED.getCode(), ErrorCode.UNAUTHORIZED.getMessage());
        byte[] bytes;
        try {
            bytes = objectMapper.writeValueAsBytes(body);
        } catch (JsonProcessingException ex) {
            bytes = "{\"success\":false}".getBytes(StandardCharsets.UTF_8);
        }
        DataBuffer buffer = response.bufferFactory().wrap(bytes);
        return response.writeWith(Mono.just(buffer));
    }

    @Override
    public int getOrder() {
        // Run before the routing filters so injected headers are forwarded to the downstream service.
        return -1;
    }
}
