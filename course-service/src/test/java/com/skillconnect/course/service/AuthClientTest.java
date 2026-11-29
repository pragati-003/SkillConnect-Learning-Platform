package com.skillconnect.course.service;

import com.skillconnect.course.dto.AuthVerifyResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestTemplate;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class AuthClientTest {

    private MockRestServiceServer mockServer;
    private AuthClient authClient;

    @BeforeEach
    void setUp() {
        RestTemplate restTemplate = new RestTemplate();
        mockServer = MockRestServiceServer.createServer(restTemplate);
        authClient = new AuthClient(restTemplate, "http://localhost:8082");
    }

    @Test
    void verifyCredentialsReturnsUserWhenAuthorized() {
        String json = """
                {
                  "id": 1,
                  "name": "SkillConnect Admin",
                  "email": "admin@skillconnect.com",
                  "role": "ADMIN"
                }
                """;

        mockServer.expect(requestTo("http://localhost:8082/api/auth/verify"))
                .andExpect(method(HttpMethod.GET))
                .andExpect(header(HttpHeaders.AUTHORIZATION, "Basic YWRtaW4="))
                .andRespond(withSuccess(json, MediaType.APPLICATION_JSON));

        Optional<AuthVerifyResponse> result = authClient.verifyCredentials("Basic YWRtaW4=");

        assertTrue(result.isPresent());
        assertEquals("ADMIN", result.get().role());
        mockServer.verify();
    }

    @Test
    void verifyCredentialsReturnsEmptyOnUnauthorized() {
        mockServer.expect(requestTo("http://localhost:8082/api/auth/verify"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withStatus(HttpStatus.UNAUTHORIZED));

        Optional<AuthVerifyResponse> result = authClient.verifyCredentials("Basic invalid");

        assertTrue(result.isEmpty());
        mockServer.verify();
    }
}
