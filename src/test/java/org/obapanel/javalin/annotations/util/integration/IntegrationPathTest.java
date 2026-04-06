package org.obapanel.javalin.annotations.util.integration;

import io.javalin.Javalin;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.obapanel.javalin.annotations.util.AnnotationsPlugin;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.function.BiFunction;
import java.util.function.Function;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class IntegrationPathTest {

    private static final Logger LOGGER = LoggerFactory.getLogger(IntegrationPathTest.class);

    private HttpClient client;
    private Javalin server;

    @BeforeEach
    public void setUp() {
        client = HttpClient.newHttpClient();
    }

    @AfterEach
    void tearsDown() {
        if (server != null) {
            server.stop();
        }
    }

    private static String getFormDataAsString(Map<String, String> formData) {
        StringBuilder formBodyBuilder = new StringBuilder();
        for (Map.Entry<String, String> singleEntry : formData.entrySet()) {
            if (formBodyBuilder.length() > 0) {
                formBodyBuilder.append("&");
            }
            formBodyBuilder.append(URLEncoder.encode(singleEntry.getKey(), StandardCharsets.UTF_8));
            formBodyBuilder.append("=");
            formBodyBuilder.append(URLEncoder.encode(singleEntry.getValue(), StandardCharsets.UTF_8));
        }
        return formBodyBuilder.toString();
    }

    String callHttpGet(String endUri) {
        return callHttp(endUri, HttpRequest.Builder::GET);
    }

    String callHttpPost(String endUri) {
        return callHttpWithForm(endUri, HttpRequest.Builder::POST);
    }

    // https://www.baeldung.com/java-httpclient-post
    String callHttpWithForm(String endUri, BiFunction<HttpRequest.Builder, HttpRequest.BodyPublisher, HttpRequest.Builder> restMethod) {
        try {
            Map<String, String> formData = new HashMap<>();
            formData.put("name", "Peter");
            HttpRequest.Builder requestBuilder = HttpRequest.newBuilder()
                    .uri(new URI(endUri));
            HttpRequest.BodyPublisher bodyPublisher = HttpRequest.BodyPublishers.ofString(getFormDataAsString(formData));
            HttpRequest request = restMethod.apply(requestBuilder, bodyPublisher).build();
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            return response.body();
        } catch (InterruptedException | URISyntaxException | IOException e) {
            throw new RuntimeException(e);
        }
    }

    String callHttp(String endUri, Function<HttpRequest.Builder, HttpRequest.Builder> restMethod) {
        try {
            HttpRequest.Builder requestBuilder = HttpRequest.newBuilder()
                    .uri(new URI(endUri));
            HttpRequest request = restMethod.apply(requestBuilder).build();
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            return response.body();
        } catch (InterruptedException | URISyntaxException | IOException e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    public void ItRestTestGet()  {
        server = new AnnotationsPlugin().
                addPackage("org.obapanel.javalin.annotations.util.integration.restPath").
                createServerWithMe();
        server.start(8080);

        // without path - wop
        String responseTextGetWop = callHttpGet("http://localhost:8080/helloGet?name=Joe");
        LOGGER.debug("responseTextGetWop {}", responseTextGetWop);
        String responseTextGetNameWop = callHttpGet("http://localhost:8080/helloGetName/Sara");
        LOGGER.debug("responseTextGetNameWop {}", responseTextGetNameWop);
        String responseTextPostWop = callHttpPost("http://localhost:8080/helloPost");
        LOGGER.debug("responseTextPostWop {}", responseTextPostWop);

        // with path - wip
        String responseTextGetWip = callHttpGet("http://localhost:8080/withPath/helloGet?name=Joe");
        LOGGER.debug("responseTextGetWip {}", responseTextGetWip);
        String responseTextGetNameWip = callHttpGet("http://localhost:8080/withPath/helloGetName/Sara");
        LOGGER.debug("responseTextGetNameWip {}", responseTextGetNameWip);
        String responseTextPostWip = callHttpPost("http://localhost:8080/withPath/helloPost");
        LOGGER.debug("responseTextPostWip {}", responseTextPostWip);

        assertEquals("RestGet wop hello Joe", responseTextGetWop);
        assertEquals("RestGet wop name hello Sara", responseTextGetNameWop);
        assertEquals("RestPost wop hello Peter", responseTextPostWop);
        assertEquals("RestGet wip hello Joe", responseTextGetWip);
        assertEquals("RestGet wip name hello Sara", responseTextGetNameWip);
        assertEquals("RestPost wip hello Peter", responseTextPostWip);

        server.stop();
    }


}
