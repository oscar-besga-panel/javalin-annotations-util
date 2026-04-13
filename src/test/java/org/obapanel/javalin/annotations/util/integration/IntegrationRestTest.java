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

public class IntegrationRestTest {


    private static final Logger LOGGER = LoggerFactory.getLogger(IntegrationRestTest.class);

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

    String callHttpPatch(String endUri) {
        return callHttpWithForm(endUri, (builder,bodyPublisher) ->
            builder.method("PATCH", bodyPublisher)
        );
    }

    String callHttpPut(String endUri) {
        return callHttpWithForm(endUri, HttpRequest.Builder::PUT);
    }

    String callHttpDelete(String endUri) {
        return callHttp(endUri, HttpRequest.Builder::DELETE);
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
                addPackage("org.obapanel.javalin.annotations.util.integration.restTest").
                createServerWithMe();
        server.start(8080);
        String responseTextGet = callHttpGet("http://localhost:8080/helloGet?name=Joe");
        LOGGER.debug("responseTextGet {}", responseTextGet);
        assertEquals("RestGet hello Joe", responseTextGet);
        server.stop();
    }

    @Test
    public void ItRestTestGetName()  {
        server = new AnnotationsPlugin().
                addPackage("org.obapanel.javalin.annotations.util.integration.restTest").
                createServerWithMe();
        server.start(8080);
        String responseTextGet = callHttpGet("http://localhost:8080/helloGetName/Joe");
        LOGGER.debug("responseTextGet {}", responseTextGet);
        assertEquals("RestGet hello Joe", responseTextGet);
        server.stop();
    }

    @Test
    public void ItRestTestPost()  {
        server = new AnnotationsPlugin().
                addPackage("org.obapanel.javalin.annotations.util.integration.restTest").
                createServerWithMe();
        server.start(8080);
        String responseTextPost = callHttpPost("http://localhost:8080/helloPost");
        LOGGER.debug("responseTextPost {}", responseTextPost);
        assertEquals("RestPost hello Peter", responseTextPost);
        server.stop();
    }

    @Test
    public void ItRestTestPut()  {
        server = new AnnotationsPlugin().
                addPackage("org.obapanel.javalin.annotations.util.integration.restTest").
                createServerWithMe();
        server.start(8080);
        String responseTextPut = callHttpPut("http://localhost:8080/helloPut");
        LOGGER.debug("responseTextPut {}", responseTextPut);
        assertEquals("RestPut hello Peter", responseTextPut);
        server.stop();
    }

    @Test
    public void ItRestTestPatch()  {
        server = new AnnotationsPlugin().
                addPackage("org.obapanel.javalin.annotations.util.integration.restTest").
                createServerWithMe();
        server.start(8080);
        String responseTextPatch = callHttpPatch("http://localhost:8080/helloPatch");
        LOGGER.debug("responseTextPatch {}", responseTextPatch);
        assertEquals("RestPatch hello Peter", responseTextPatch);
        server.stop();
    }

    @Test
    public void ItRestTestDeleteName()  {
        server = new AnnotationsPlugin().
                addPackage("org.obapanel.javalin.annotations.util.integration.restTest").
                createServerWithMe();
        server.start(8080);
        String responseTextDelete = callHttpDelete("http://localhost:8080/helloDeleteName/Joe");
        LOGGER.debug("responseTextDelete {}", responseTextDelete);
        assertEquals("RestDelete hello Joe", responseTextDelete);
        server.stop();
    }


}
