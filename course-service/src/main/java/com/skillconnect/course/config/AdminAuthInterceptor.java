package com.skillconnect.course.config;

import com.skillconnect.course.dto.AuthVerifyResponse;
import com.skillconnect.course.service.AuthClient;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.io.IOException;
import java.util.Optional;

@Component
public class AdminAuthInterceptor implements HandlerInterceptor {

    private final AuthClient authClient;

    public AdminAuthInterceptor(AuthClient authClient) {
        this.authClient = authClient;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws IOException {
        String method = request.getMethod();
        if (HttpMethod.OPTIONS.matches(method)
            || HttpMethod.GET.matches(method)
            || HttpMethod.HEAD.matches(method)) {
        return true;
    }

        String authHeader = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (authHeader == null || !authHeader.startsWith("Basic ")) {
            writeError(response, HttpServletResponse.SC_UNAUTHORIZED, "Unauthorized",
                    "Basic authentication credentials are required");
            return false;
        }

        try {
            Optional<AuthVerifyResponse> verified = authClient.verifyCredentials(authHeader);
            if (verified.isEmpty()) {
                writeError(response, HttpServletResponse.SC_UNAUTHORIZED, "Unauthorized",
                        "Invalid username or password");
                return false;
            }
            if (!"ADMIN".equalsIgnoreCase(verified.get().role())) {
                writeError(response, HttpServletResponse.SC_FORBIDDEN, "Forbidden",
                        "Admin role is required to manage courses");
                return false;
            }
            return true;
        } catch (IllegalStateException ex) {
            writeError(response, HttpServletResponse.SC_SERVICE_UNAVAILABLE, "Service Unavailable",
                    ex.getMessage());
            return false;
        }
    }

    private void writeError(HttpServletResponse response, int status, String error, String message) throws IOException {
        response.setStatus(status);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        String escapedMessage = message.replace("\"", "\\\"");
        response.getWriter().write(
                "{\"status\":" + status + ",\"error\":\"" + error + "\",\"message\":\"" + escapedMessage + "\"}"
        );
    }
}
