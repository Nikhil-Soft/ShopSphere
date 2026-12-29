
package com.shopsphere.security;

import com.shopsphere.support.repository.SupportTicketRepository;
import com.shopsphere.user.entity.User;
import com.shopsphere.user.repository.UserRepository;

import io.jsonwebtoken.JwtException;

import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

import java.security.Principal;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
public class WebSocketJwtInterceptor implements ChannelInterceptor {

    private static final String SHIPMENT_DESTINATION =
            "/user/queue/shipment-updates";

    private static final Pattern TICKET_DESTINATION =
            Pattern.compile("^/topic/support/tickets/(\\d+)$");

    private final JwtService jwtService;
    private final UserRepository userRepository;
    private final SupportTicketRepository ticketRepository;

    public WebSocketJwtInterceptor(
            JwtService jwtService,
            UserRepository userRepository,
            SupportTicketRepository ticketRepository) {

        this.jwtService = jwtService;
        this.userRepository = userRepository;
        this.ticketRepository = ticketRepository;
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
            authenticate(accessor);
        }

        // Validate subscription destinations.
        if (command == StompCommand.SUBSCRIBE) {
            validateSubscription(accessor);
        }

        // Clients must use existing REST APIs to send messages.
        if (command == StompCommand.SEND) {
            throw new AccessDeniedException(
                    "Client messages are not allowed"
            );
        }

        return message;
    }

    private void authenticate(StompHeaderAccessor accessor) {

        String authHeader =
                accessor.getFirstNativeHeader("Authorization");

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            throw new AccessDeniedException(
                    "Missing WebSocket authentication token"
            );
        }

        String token = authHeader.substring(7);

        try {
            String email = jwtService.extractUsername(token);

            User user = userRepository.findByEmail(email)
                    .orElseThrow(() ->
                            new AccessDeniedException("User not found")
                    );

            if (!user.isEnabled()
                    || !jwtService.isTokenValid(token, user)) {
                throw new AccessDeniedException(
                        "Invalid or expired JWT token"
                );
            }

            UsernamePasswordAuthenticationToken authentication =
                    new UsernamePasswordAuthenticationToken(
                            user,
                            null,
                            user.getAuthorities()
                    );

            accessor.setUser(authentication);

        } catch (JwtException | IllegalArgumentException exception) {
            throw new AccessDeniedException(
                    "WebSocket authentication failed",
                    exception
            );
        }
    }

    private void validateSubscription(StompHeaderAccessor accessor) {

        Principal principal = accessor.getUser();

        if (!(principal instanceof Authentication authentication)
                || !(authentication.getPrincipal() instanceof User user)) {
            throw new AccessDeniedException(
                    "Unauthenticated WebSocket subscription"
            );
        }

        String destination = accessor.getDestination();

        if (destination == null) {
            throw new AccessDeniedException(
                    "Invalid subscription destination"
            );
        }

        // Preserve existing shipment updates.
        if (SHIPMENT_DESTINATION.equals(destination)) {
            return;
        }

        // Validate support ticket subscriptions.
        Matcher matcher = TICKET_DESTINATION.matcher(destination);

        if (!matcher.matches()) {
            throw new AccessDeniedException(
                    "Subscription destination is not allowed"
            );
        }

        Long ticketId = Long.valueOf(matcher.group(1));

        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_ADMIN"));

        boolean isCustomer = authentication.getAuthorities().stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_CUSTOMER"));

        if (isAdmin) {
            if (!ticketRepository.existsById(ticketId)) {
                throw new AccessDeniedException("Ticket not found");
            }
            return;
        }

        if (isCustomer) {
            boolean ownsTicket = ticketRepository
                    .findByIdAndCustomer_Id(ticketId, user.getId())
                    .isPresent();

            if (!ownsTicket) {
                throw new AccessDeniedException(
                        "You cannot access this ticket"
                );
            }
            return;
        }

        throw new AccessDeniedException("Access denied");
    }
}
