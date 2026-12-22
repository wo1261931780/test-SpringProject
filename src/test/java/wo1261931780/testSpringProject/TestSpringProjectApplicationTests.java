package wo1261931780.testSpringProject;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.env.Environment;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Slf4j
class TestSpringProjectApplicationTests {

    @Autowired
    private Environment environment;

    private final ObjectMapper jsonMapper = new ObjectMapper();

    @Test
    void contextLoads() {
        log.info("我是测试…………………………………………");
    }

    @Test
    void realHttpServerServesWelcomeHealthAndOpenApi() throws Exception {
        String port = environment.getProperty("local.server.port");
        assertTrue(port != null && !port.isBlank(), "Servlet web server should bind a real port");
        String base = "http://127.0.0.1:" + port;
        String auth = "Basic " + Base64.getEncoder().encodeToString("test-user:test-only-password".getBytes(StandardCharsets.UTF_8));
        HttpClient client = HttpClient.newHttpClient();

        HttpResponse<String> welcome = client.send(
                HttpRequest.newBuilder(URI.create(base + "/")).header("Authorization", auth).GET().build(),
                HttpResponse.BodyHandlers.ofString());
        assertEquals(200, welcome.statusCode(), welcome.body());
        assertTrue(welcome.body().contains("welcome to my open source project"), welcome.body());

        HttpResponse<String> health = client.send(
                HttpRequest.newBuilder(URI.create(base + "/actuator/health")).header("Authorization", auth).GET().build(),
                HttpResponse.BodyHandlers.ofString());
        assertEquals(200, health.statusCode(), health.body());
        assertEquals("UP", jsonMapper.readTree(health.body()).path("status").asText());

        HttpResponse<String> openApi = client.send(
                HttpRequest.newBuilder(URI.create(base + "/v3/api-docs")).header("Authorization", auth).GET().build(),
                HttpResponse.BodyHandlers.ofString());
        assertEquals(200, openApi.statusCode(), openApi.body());
        JsonNode doc = jsonMapper.readTree(openApi.body());
        assertTrue(doc.path("openapi").asText().startsWith("3."), openApi.body());
        assertTrue(doc.path("paths").has("/"), "OpenAPI paths should include welcome endpoint");
    }
}
