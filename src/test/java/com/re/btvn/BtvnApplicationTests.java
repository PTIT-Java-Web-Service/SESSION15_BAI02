package com.re.btvn;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.env.Environment;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Base64;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class BtvnApplicationTests {

    @Autowired
    private Environment environment;

    private final HttpClient client = HttpClient.newHttpClient();

    private int getPort() {
        String portStr = environment.getProperty("local.server.port");
        return portStr != null ? Integer.parseInt(portStr) : 8080;
    }

    @Test
    void contextLoads() {
    }

    @Test
    void testPublicApiAuthEndpoints() throws Exception {
        int port = getPort();
        
        // Test /api/auth/login is public
        HttpRequest loginRequest = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:" + port + "/api/auth/login"))
                .POST(HttpRequest.BodyPublishers.noBody())
                .build();
        HttpResponse<String> loginResponse = client.send(loginRequest, HttpResponse.BodyHandlers.ofString());
        assertThat(loginResponse.statusCode()).isEqualTo(200);
        assertThat(loginResponse.body()).isEqualTo("API Login Success (Public)");

        // Test /api/auth/register is public
        HttpRequest registerRequest = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:" + port + "/api/auth/register"))
                .POST(HttpRequest.BodyPublishers.noBody())
                .build();
        HttpResponse<String> registerResponse = client.send(registerRequest, HttpResponse.BodyHandlers.ofString());
        assertThat(registerResponse.statusCode()).isEqualTo(200);
        assertThat(registerResponse.body()).isEqualTo("API Register Success (Public)");
    }

    @Test
    void testApiDataRequiresAuthentication() throws Exception {
        int port = getPort();
        
        // Test /api/data without credentials returns 401 Unauthorized
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:" + port + "/api/data"))
                .GET()
                .build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        assertThat(response.statusCode()).isEqualTo(401);
    }

    @Test
    void testApiDataAllowedForAuthenticatedUser() throws Exception {
        int port = getPort();
        
        // Test /api/data with valid Basic Auth credentials returns 200 OK
        String authHeader = "Basic " + Base64.getEncoder().encodeToString("user:password".getBytes());
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:" + port + "/api/data"))
                .header("Authorization", authHeader)
                .GET()
                .build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(response.body()).isEqualTo("Secure API Data (Authenticated)");
    }
}
