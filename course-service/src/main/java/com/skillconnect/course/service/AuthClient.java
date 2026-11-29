package com.skillconnect.course.service;

import com.skillconnect.course.dto.AuthVerifyResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.util.Optional;

@Component
public class AuthClient {

    private final RestTemplate restTemplate;
    private final String enrollmentServiceUrl;

    public AuthClient(
            RestTemplate restTemplate,
            @Value("${enrollment.service.url:http://localhost:8082}") String enrollmentServiceUrl
    ) {
        this.restTemplate = restTemplate;
        this.enrollmentServiceUrl = enrollmentServiceUrl;
    }

    public Optional<AuthVerifyResponse> verifyCredentials(String authorizationHeader) {
        HttpHeaders headers = new HttpHeaders();
        headers.set(HttpHeaders.AUTHORIZATION, authorizationHeader);
        HttpEntity<Void> entity = new HttpEntity<>(headers);

        try {
            ResponseEntity<AuthVerifyResponse> response = restTemplate.exchange(
                    enrollmentServiceUrl + "/api/auth/verify",
                    HttpMethod.GET,
                    entity,
                    AuthVerifyResponse.class
            );
            return Optional.ofNullable(response.getBody());
        } catch (HttpClientErrorException.Unauthorized | HttpClientErrorException.Forbidden ex) {
            return Optional.empty();
        } catch (RestClientException ex) {
            throw new IllegalStateException("Unable to reach Enrollment Service for authentication verification", ex);
        }
    }
}
