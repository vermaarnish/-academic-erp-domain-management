package com.academic.erp.security;

import lombok.RequiredArgsConstructor;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final CustomOidcUserService customOidcUserService;

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http) throws Exception {

        http
                .authorizeHttpRequests(auth -> auth

                        // Public endpoints
                        .requestMatchers(
                                "/",
                                "/login",
                                "/error",
                                "/oauth2/**",
                                "/login/oauth2/**"
                        ).permitAll()

                        // Authentication details
                        .requestMatchers("/api/auth/**")
                        .hasAnyRole("ADMIN", "USER")

                        // Only Admin can view students
                        .requestMatchers(
                                "/api/domains/*/students"
                        ).hasRole("ADMIN")

                        // Both roles can view domains
                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/domains",
                                "/api/domains/*"
                        ).hasAnyRole("ADMIN", "USER")

                        // Only Admin can create domains
                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/domains"
                        ).hasRole("ADMIN")

                        // Only Admin can update domains
                        .requestMatchers(
                                HttpMethod.PUT,
                                "/api/domains/*"
                        ).hasRole("ADMIN")

                        // Only Admin can delete domains
                        .requestMatchers(
                                HttpMethod.DELETE,
                                "/api/domains/*"
                        ).hasRole("ADMIN")

                        .anyRequest().denyAll()
                )

                // Configure Google OAuth
                .oauth2Login(oauth -> oauth

                        .userInfoEndpoint(userInfo -> userInfo
                                .oidcUserService(customOidcUserService)
                        )

                        .defaultSuccessUrl(
                                "http://localhost:5173/", true
                        )

                        // Handle authentication failures
                        .failureHandler((request, response, exception) -> {

                            String errorCode = "login_failed";

                            if (exception instanceof
                                    OAuth2AuthenticationException ex) {

                                String code =
                                        ex.getError().getErrorCode();

                                if ("employee_not_found".equals(code)) {

                                    errorCode = "employee_not_found";

                                } else if ("unverified_email".equals(code)) {

                                    errorCode = "unverified_email";
                                }
                            }

                            response.sendRedirect(
                                    "http://localhost:5173/?error="
                                            + errorCode
                            );
                        })
                )

                // Unauthenticated request handling
                .exceptionHandling(exception -> exception
                        .authenticationEntryPoint(
                                new HttpStatusEntryPoint(
                                        HttpStatus.UNAUTHORIZED)
                        )
                )

                // Logout configuration
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .invalidateHttpSession(true)
                        .deleteCookies("JSESSIONID")
                        .logoutSuccessHandler(
                                (request, response, authentication) ->
                                        response.setStatus(204)
                        )
                );

        return http.build();
    }
}