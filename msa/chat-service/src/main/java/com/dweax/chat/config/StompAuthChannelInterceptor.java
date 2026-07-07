package com.dweax.chat.config;

import com.dweax.common.exception.BusinessException;
import com.dweax.common.security.jwt.JwtParser;
import io.jsonwebtoken.Claims;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.MessagingException;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

/**
 * Authenticates the STOMP CONNECT frame: it reads the {@code Authorization: Bearer} native header,
 * validates the JWT and binds the resulting {@link AuthPrincipal} as the session user so message
 * handlers can identify the sender. A missing or invalid token rejects the connection. The gateway
 * does not authenticate the WebSocket handshake, so this is the trust boundary for chat sockets.
 */
@Component
public class StompAuthChannelInterceptor implements ChannelInterceptor {

    private static final String BEARER_PREFIX = "Bearer ";

    private final JwtParser jwtParser;

    public StompAuthChannelInterceptor(JwtParser jwtParser) {
        this.jwtParser = jwtParser;
    }

    @Override
    public Message<?> preSend(Message<?> message, MessageChannel channel) {
        StompHeaderAccessor accessor =
                MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);
        if (accessor != null && StompCommand.CONNECT.equals(accessor.getCommand())) {
            // Bind the user to the message's own (mutable) accessor so it propagates to SEND frames.
            accessor.setUser(authenticate(accessor));
        }
        return message;
    }

    private StompPrincipal authenticate(StompHeaderAccessor accessor) {
        String header = accessor.getFirstNativeHeader("Authorization");
        if (!StringUtils.hasText(header) || !header.startsWith(BEARER_PREFIX)) {
            throw new MessagingException("Missing bearer token on STOMP CONNECT");
        }
        try {
            Claims claims = jwtParser.parse(header.substring(BEARER_PREFIX.length()));
            return new StompPrincipal(jwtParser.toPrincipal(claims));
        } catch (BusinessException ex) {
            throw new MessagingException("Invalid token on STOMP CONNECT", ex);
        }
    }
}
