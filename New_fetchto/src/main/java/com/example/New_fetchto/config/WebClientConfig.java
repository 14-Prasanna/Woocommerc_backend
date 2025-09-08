package com.example.New_fetchto.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@Configuration
public class WebClientConfig {

    // Hardcoded URL for Spring Boot B
    private static final String COURIER_OFFICE_URL = "http://localhost:8082/api/";

    @Bean
    public WebClient webClient() {
        return WebClient.builder()
                .baseUrl(COURIER_OFFICE_URL)
                .defaultHeaders(httpHeaders -> {
                    // Hardcoded basic auth (replace with actual credentials)
                    String username = "admin";
                    String password = "secret123";
                    String auth = username + ":" + password;
                    String encodedAuth = java.util.Base64.getEncoder().encodeToString(auth.getBytes());
                    httpHeaders.set(HttpHeaders.AUTHORIZATION, "Basic " + encodedAuth);
                })
                .filter((request, next) -> {
                    return next.exchange(request).flatMap(response -> {
                        if (response.statusCode().is3xxRedirection()) {
                            System.out.println("Redirect detected: " + response.statusCode() + " - " + response.headers().asHttpHeaders());
                            return response.bodyToMono(String.class).map(body -> {
                                throw new RuntimeException("Redirected with status " + response.statusCode() + ": " + body);
                            });
                        }
                        if (response.statusCode().is4xxClientError()) {
                            System.out.println("Client error: " + response.statusCode() + " - " + response.headers().asHttpHeaders());
                            return response.bodyToMono(String.class).map(body -> {
                                throw new RuntimeException("Client error with status " + response.statusCode() + ": " + body);
                            });
                        }
                        return Mono.just(response);
                    });
                })
                .build();
    }
}