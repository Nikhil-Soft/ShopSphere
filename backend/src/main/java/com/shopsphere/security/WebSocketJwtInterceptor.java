
package com.shopsphere.security;

import com.shopsphere.user.entity.User;
import com.shopsphere.user.repository.UserRepository;

import io.jsonwebtoken.JwtException;

import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Component;

import java.security.Principal;

@Component
public class WebSocketJwtInterceptor implements ChannelInterceptor {

    private static final String SHIPMENT_DESTINATION =
            "/user/queue/shipment-updates";

    private final JwtService jwtService;
    private final UserRepository userRepository;

    public WebSocketJwtInterceptor(
            JwtService jwtService,
            UserRepository userRepository) {

        this.jwtService = jwtService;
        this.userRepository = userRepository;
    }

    @Override
    public Message<?> preSend(
            Message<?> message,
            MessageChannel channel) {

        StompHeaderAccessor accessor =
                MessageHeaderAccessor.getAccessor(
                        message,
                        StompHeaderAccessor.class
                );

        if (accessor == null) {
            return message;
        }

        StompCommand command = accessor.getCommand();

        // Authenticate WebSocket connection.
        if (command == StompCommand.CONNECT) {

            String authHeader =
                    accessor.getFirstNativeHeader("Authorization");

            if (authHeader == null ||
                    !authHeader.startsWith("Bearer ")) {

                throw new IllegalArgumentException(
                        "Missing WebSocket authentication token"
                );
            }

            String token = authHeader.substring(7);

            try {
                String email = jwtService.extractUsername(token);

                User user = userRepository.findByEmail(email)
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "User not found"
                                )
                        );

                if (!user.isEnabled() ||
                        !jwtService.isTokenValid(token, user)) {

                    throw new IllegalArgumentException(
                            "Invalid or expired JWT token"
                    );
                }

                UsernamePasswordAuthenticationToken authentication =
                        new UsernamePasswordAuthenticationToken(
                                email,
                                null,
                                user.getAuthorities()
                        );

                accessor.setUser(authentication);

            } catch (JwtException | IllegalArgumentException exception) {

                throw new IllegalArgumentException(
                        "WebSocket authentication failed",
                        exception
                );
            }
        }

        // Validate subscriptions.
        if (command == StompCommand.SUBSCRIBE) {

            Principal principal = accessor.getUser();

            if (principal == null) {
                throw new IllegalArgumentException(
                        "Unauthenticated WebSocket subscription"
                );
            }

            String destination = accessor.getDestination();

            if (!SHIPMENT_DESTINATION.equals(destination)) {
                throw new IllegalArgumentException(
                        "Subscription destination is not allowed"
                );
            }
        }

        // Clients cannot publish messages to the backend.
        if (command == StompCommand.SEND) {
            throw new IllegalArgumentException(
                    "Client messages are not allowed"
            );
        }

        return message;
    }
}
