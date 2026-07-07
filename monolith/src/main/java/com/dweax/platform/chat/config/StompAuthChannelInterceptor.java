package com.dweax.platform.chat.config;

import com.dweax.platform.auth.jwt.AuthUser;
import com.dweax.platform.auth.jwt.JwtProvider;
import com.dweax.platform.common.exception.BusinessException;
import io.jsonwebtoken.Claims;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.MessagingException;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * Authenticates the STOMP CONNECT frame: it reads the {@code Authorization: Bearer} native
 * header, validates the JWT and binds the resulting {@link AuthUser} as the session user so
 * message handlers can identify the sender. A missing or invalid token rejects the connection.
 */
@Component
public class StompAuthChannelInterceptor implements ChannelInterceptor {

    private static final String BEARER_PREFIX = "Bearer ";

    private final JwtProvider jwtProvider;

    public StompAuthChannelInterceptor(JwtProvider jwtProvider) {
        this.jwtProvider = jwtProvider;
    }

    @Override
    public Message<?> preSend(Message<?> message, MessageChannel channel) {
        StompHeaderAccessor accessor =
                MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);
        if (accessor != null && StompCommand.CONNECT.equals(accessor.getCommand())) {
            // Set on the message's own (mutable) accessor so the user is bound to the session
            // and propagated to subsequent SEND frames.
            accessor.setUser(authenticate(accessor));
        }
        return message;
    }

    private UsernamePasswordAuthenticationToken authenticate(StompHeaderAccessor accessor) {
        String header = accessor.getFirstNativeHeader("Authorization");
        if (!StringUtils.hasText(header) || !header.startsWith(BEARER_PREFIX)) {
            throw new MessagingException("Missing bearer token on STOMP CONNECT");
        }
        try {
            Claims claims = jwtProvider.parse(header.substring(BEARER_PREFIX.length()));
            AuthUser principal = jwtProvider.toAuthUser(claims);
            var authorities = List.of(new SimpleGrantedAuthority("ROLE_" + principal.role().name()));
            return new UsernamePasswordAuthenticationToken(principal, null, authorities);
        } catch (BusinessException ex) {
            throw new MessagingException("Invalid token on STOMP CONNECT", ex);
        }
    }
}
