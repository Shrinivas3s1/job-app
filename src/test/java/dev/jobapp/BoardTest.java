package dev.jobapp;

import java.net.CookieManager;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import tools.jackson.databind.ObjectMapper;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {
    "spring.datasource.url=jdbc:h2:mem:board",
    "spring.security.user.name=tester",
    "spring.security.user.password=test-only"
})
class BoardTest {
    @Value("${local.server.port}")
    private int port;

    private final HttpClient browser = HttpClient.newBuilder().cookieHandler(new CookieManager()).build();
    private final ObjectMapper json = new ObjectMapper();
    private String token;

    private String call(String method, String path, String body, int status) throws Exception {
        var request = HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + port + path));
        if (token != null) request.header("X-CSRF-TOKEN", token);
        request.header("Content-Type", path.equals("/api/login") ? "application/x-www-form-urlencoded" : "application/json");
        var response = browser.send(request.method(method, HttpRequest.BodyPublishers.ofString(body)).build(),
            HttpResponse.BodyHandlers.ofString());
        assertEquals(status, response.statusCode(), method + " " + path + " " + response.body());
        return response.body();
    }

    private void session() throws Exception {
        token = json.readTree(call("GET", "/api/session", "", 200)).get("csrf").asString();
    }

    @Test
    void authenticatedLifecycle() throws Exception {
        call("GET", "/api/jobs", "", 401);
        session();
        call("POST", "/api/login", "username=tester&password=incorrect", 401);
        call("POST", "/api/login", "username=tester&password=test-only", 204);
        token = null;
        call("POST", "/api/jobs", "{}", 403);
        session();
        call("POST", "/api/jobs", "{}", 400);
        String input = """
            {"postProfile":"Developer","postDesc":"Build APIs","reqExperience":2,"postTechStack":["Java","SQL"]}
            """;
        var created = json.readTree(call("POST", "/jobPost", input, 201));
        long id = created.get("postId").asLong();
        assertTrue(call("GET", "/jobPosts/keyword/devel", "", 200).contains("Developer"));
        call("PUT", "/api/jobs/" + id, input.replace("Developer", "Engineer"), 200);
        assertTrue(call("GET", "/jobPost/" + id, "", 200).contains("Engineer"));
        call("DELETE", "/jobPost/" + id, "", 204);
        call("GET", "/api/jobs/" + id, "", 404);
        call("POST", "/api/examples", "", 200);
        call("POST", "/api/examples", "", 409);
        assertEquals(5, json.readTree(call("GET", "/jobPosts", "", 200)).size());
        call("POST", "/api/logout", "", 204);
        call("GET", "/jobPosts", "", 401);
    }
}
