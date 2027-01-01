//package com.shopsphere.config;
//
//import com.shopsphere.security.JwtAuthenticationFilter;
//
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//import org.springframework.http.HttpMethod;
//import org.springframework.security.config.annotation.web.builders.HttpSecurity;
//import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
//import org.springframework.security.config.http.SessionCreationPolicy;
//import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
//import org.springframework.security.crypto.password.PasswordEncoder;
//import org.springframework.security.web.SecurityFilterChain;
//import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
//
//@Configuration
//@EnableWebSecurity
//public class SecurityConfig {
//
//    private final JwtAuthenticationFilter jwtAuthenticationFilter;
//
//    public SecurityConfig(
//            JwtAuthenticationFilter jwtAuthenticationFilter) {
//
//        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
//    }
//
//    @Bean
//    public PasswordEncoder passwordEncoder() {
//        return new BCryptPasswordEncoder();
//    }
//
//    @Bean
//    public SecurityFilterChain securityFilterChain(
//            HttpSecurity http) throws Exception {
//
//        http
//                .csrf(csrf -> csrf.disable())
//
//                .sessionManagement(session ->
//                        session.sessionCreationPolicy(
//                                SessionCreationPolicy.STATELESS
//                        )
//                )
//
//                .authorizeHttpRequests(auth -> auth
//
//                        .requestMatchers(
//                                "/api/v1/auth/**",
//                                "/api/v1/health",
//                                "/actuator/health"
//                        ).permitAll()
//
//                        .requestMatchers("/api/v1/admin/**")
//                        .hasRole("ADMIN")
//
//                        .requestMatchers(HttpMethod.GET, "/api/v1/products/**")
//                        .permitAll()
//
//                        .requestMatchers(HttpMethod.GET, "/api/v1/categories/**")
//                        .permitAll()
//
//                        .anyRequest().authenticated()
//                )
//
//                .addFilterBefore(
//                        jwtAuthenticationFilter,
//                        UsernamePasswordAuthenticationFilter.class
//                ).exceptionHandling(ex -> ex
//                        .authenticationEntryPoint(
//                                new org.springframework.security.web.authentication.HttpStatusEntryPoint(
//                                        org.springframework.http.HttpStatus.UNAUTHORIZED
//                                )
//                        )
//                        .accessDeniedHandler((request, response, exception) ->
//                                response.setStatus(
//                                        org.springframework.http.HttpStatus.FORBIDDEN.value()
//                                )
//                        )
//                ).authorizeHttpRequests(auth -> auth
//
//                        .requestMatchers(
//                                "/api/v1/auth/**",
//                                "/api/v1/health",
//                                "/actuator/health"
//                        ).permitAll()
//
//                        .requestMatchers("/api/v1/admin/**")
//                        .hasRole("ADMIN")
//
//                        .requestMatchers(
//                                HttpMethod.GET,
//                                "/api/v1/products/**",
//                                "/api/v1/categories/**"
//                        ).permitAll()
//
//                        .anyRequest().authenticated()
//                );
//
//        return http.build();
//    }
//}
//



//package com.shopsphere.config;
//
//import com.shopsphere.security.JwtAuthenticationFilter;
//
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//import org.springframework.http.HttpMethod;
//import org.springframework.http.HttpStatus;
//import org.springframework.security.config.annotation.web.builders.HttpSecurity;
//import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
//import org.springframework.security.config.http.SessionCreationPolicy;
//import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
//import org.springframework.security.crypto.password.PasswordEncoder;
//import org.springframework.security.web.SecurityFilterChain;
//import org.springframework.security.web.authentication.HttpStatusEntryPoint;
//import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
//
//@Configuration
//@EnableWebSecurity
//public class SecurityConfig {
//
//    private final JwtAuthenticationFilter jwtAuthenticationFilter;
//
//    public SecurityConfig(JwtAuthenticationFilter jwtAuthenticationFilter) {
//        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
//    }
//
//    @Bean
//    public PasswordEncoder passwordEncoder() {
//        return new BCryptPasswordEncoder();
//    }
//
//    @Bean
//    public SecurityFilterChain securityFilterChain(
//            HttpSecurity http) throws Exception {
//
//        http
//                .csrf(csrf -> csrf.disable())
//
//                .sessionManagement(session ->
//                        session.sessionCreationPolicy(
//                                SessionCreationPolicy.STATELESS
//                        )
//                )
//
//                .authorizeHttpRequests(auth -> auth
//
//                        // Public authentication and health endpoints
//                        .requestMatchers(
//                                "/api/v1/auth/**",
//                                "/api/v1/health",
//                                "/actuator/health"
//                        ).permitAll()
//
//                        // Admin endpoints
//                        .requestMatchers("/api/v1/admin/**")
//                        .hasRole("ADMIN")
//
//                        // Public product and category GET endpoints
//                        .requestMatchers(
//                                HttpMethod.GET,
//                                "/api/v1/products/**",
//                                "/api/v1/categories/**"
//                        ).permitAll()
//
//                        // All remaining endpoints require authentication
//                        .anyRequest().authenticated()
//                )
//
//                .exceptionHandling(ex -> ex
//                        .authenticationEntryPoint(
//                                new HttpStatusEntryPoint(
//                                        HttpStatus.UNAUTHORIZED
//                                )
//                        )
//                        .accessDeniedHandler((request, response, exception) ->
//                                response.setStatus(
//                                        HttpStatus.FORBIDDEN.value()
//                                )
//                        )
//                )
//
//                .addFilterBefore(
//                        jwtAuthenticationFilter,
//                        UsernamePasswordAuthenticationFilter.class
//                );
//
//        return http.build();
//    }
//}


package com.shopsphere.config;

import com.shopsphere.security.JwtAuthenticationFilter;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;


@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    public SecurityConfig(JwtAuthenticationFilter jwtAuthenticationFilter) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {

        CorsConfiguration configuration = new CorsConfiguration();

        configuration.setAllowedOrigins(
                List.of("http://localhost:5173")
        );

        configuration.setAllowedMethods(
                List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS")
        );

//        configuration.setAllowedHeaders(
//                List.of("Authorization", "Content-Type", "Accept")
//        );

//        configuration.setAllowCredentials(true);

        configuration.setAllowedHeaders(List.of("*"));
        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source =
                new UrlBasedCorsConfigurationSource();

        source.registerCorsConfiguration("/**", configuration);

        return source;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http) throws Exception {

        http
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .csrf(csrf -> csrf.disable())

                .sessionManagement(session ->
                        session.sessionCreationPolicy(
                                SessionCreationPolicy.STATELESS
                        )
                )

                .authorizeHttpRequests(auth -> auth

                        // Allow CORS preflight requests
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()

                        // Public authentication and health endpoints
                        .requestMatchers(
                                "/api/v1/auth/**",
                                "/api/v1/health",
                                "/actuator/health"
                        ).permitAll()

                        // Public access to uploaded product images
                        .requestMatchers(
                                HttpMethod.GET,
                                "/uploads/products/**"
                        ).permitAll()

                        // Admin endpoints
                        .requestMatchers("/api/v1/admin/**")
                        .hasRole("ADMIN")

                        // Public product and category GET endpoints
                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/v1/products/**",
                                "/api/v1/categories/**"
                        ).permitAll()

                        // Wishlist APIs - authenticated customers
                        .requestMatchers("/api/v1/wishlist/**")
                        .hasRole("CUSTOMER")

                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/v1/products/*/reviews",
                                "/api/v1/products/*/reviews/summary"
                        ).permitAll()

                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/v1/products/*/reviews"
                        ).hasRole("CUSTOMER")

                        .requestMatchers(
                                HttpMethod.DELETE,
                                "/api/v1/reviews/**"
                        ).hasRole("CUSTOMER")

                        // WebSocket handshake endpoint.
                        // Actual STOMP authentication is handled by WebSocketJwtInterceptor.
                        .requestMatchers("/ws", "/ws/**").permitAll()

                        .requestMatchers("/api/v1/support/**")
                        .hasRole("CUSTOMER")

                        .requestMatchers("/api/v1/users/addresses/**")
                        .hasRole("CUSTOMER")

                        // All remaining endpoints require authentication
                        .anyRequest().authenticated()
                )

                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint(
                                new HttpStatusEntryPoint(
                                        HttpStatus.UNAUTHORIZED
                                )
                        )
                        .accessDeniedHandler((request, response, exception) ->
                                response.setStatus(
                                        HttpStatus.FORBIDDEN.value()
                                )
                        )
                )

                .addFilterBefore(
                        jwtAuthenticationFilter,
                        UsernamePasswordAuthenticationFilter.class
                );

        return http.build();
    }
}
