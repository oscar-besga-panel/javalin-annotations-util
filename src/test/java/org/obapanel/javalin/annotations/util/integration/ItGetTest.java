package org.obapanel.javalin.annotations.util.integration;

import io.javalin.Javalin;
import org.junit.jupiter.api.Test;
import org.obapanel.javalin.annotations.util.AnnotationsPlugin;
import org.obapanel.javalin.annotations.util.PackageUtil;
import org.obapanel.javalin.annotations.util.integration.restGet.RestGet1;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class ItGetTest {

    private static final Logger LOGGER = LoggerFactory.getLogger(ItGetTest.class);


    @Test
    public void ItRestTest0() throws URISyntaxException {
        AnnotationsPlugin annotationsPlugin = new AnnotationsPlugin().addClass(RestGet1.class);
        Javalin server = Javalin.create( config -> {
            config.registerPlugin(annotationsPlugin);
            config.routes.get("x", ctx -> { ctx.result("X");});
        });
        server.start(8080);

        try {
            HttpClient client = HttpClient.newHttpClient();
            HttpRequest request1 = HttpRequest.newBuilder()
                    .uri(new URI("http://localhost:8080/x"))
                    .GET().build();
            HttpResponse<String> response1 = client.send(request1, HttpResponse.BodyHandlers.ofString());
            String responseText1 = response1.body();
            LOGGER.debug("responseText1 {}", responseText1);
            assertEquals("X", responseText1);
        } catch (IOException | InterruptedException e) {
            throw new RuntimeException(e);
        }
        server.stop();
    }


    @Test
    public void ItRestTest1() throws URISyntaxException {
        AnnotationsPlugin annotationsPlugin = new AnnotationsPlugin().addClass(RestGet1.class);
        Javalin server = Javalin.create( config -> {
            config.registerPlugin(annotationsPlugin);
        });
        server.start(8080);

        try {
            HttpClient client = HttpClient.newHttpClient();
            HttpRequest request1 = HttpRequest.newBuilder()
                    .uri(new URI("http://localhost:8080/hello11?name=test1"))
                    .GET().build();
            HttpResponse<String> response1 = client.send(request1, HttpResponse.BodyHandlers.ofString());
            String responseText1 = response1.body();
            LOGGER.debug("responseText1 {}", responseText1);
            assertEquals("RestGet1 hello11 name test1", responseText1);
        } catch (IOException | InterruptedException e) {
            throw new RuntimeException(e);
        }
        server.stop();
    }

    @Test
    public void ItRestTest2() throws URISyntaxException {
        AnnotationsPlugin annotationsPlugin = new AnnotationsPlugin().addPackage("org.obapanel.javalin.annotations.util.integration.restGet");
        Javalin server = Javalin.create( config -> {
            config.registerPlugin(annotationsPlugin);
        });
        server.start(8080);
        try {
            HttpClient client = HttpClient.newHttpClient();
            HttpRequest request21 = HttpRequest.newBuilder()
                    .uri(new URI("http://localhost:8080/hello11?name=test21"))
                    .GET().build();
            HttpResponse<String> response21 = client.send(request21, HttpResponse.BodyHandlers.ofString());
            String responseText21 = response21.body();
            LOGGER.debug("responseText2.1 {}", responseText21);
            HttpRequest request22 = HttpRequest.newBuilder()
                    .uri(new URI("http://localhost:8080/hello22?name=test22"))
                    .GET().build();
            HttpResponse<String> response22 = client.send(request22, HttpResponse.BodyHandlers.ofString());
            String responseText22 = response22.body();
            LOGGER.debug("responseText2.2 {}", responseText22);

            assertEquals("RestGet1 hello11 name test21", responseText21);
            assertEquals("RestGet2 hello22 name test22", responseText22);
        } catch (IOException | InterruptedException e) {
            throw new RuntimeException(e);
        }
        server.stop();
    }

    @Test
    public void ItRestTest3() throws URISyntaxException {
        AnnotationsPlugin annotationsPlugin = new AnnotationsPlugin().addInstance(new RestGet1("_x_ "));
        Javalin server = Javalin.create( config -> {
            config.registerPlugin(annotationsPlugin);
        });
        server.start(8080);

        try {
            HttpClient client = HttpClient.newHttpClient();
            HttpRequest request3 = HttpRequest.newBuilder()
                    .uri(new URI("http://localhost:8080/hello11?name=test3"))
                    .GET().build();
            HttpResponse<String> response3 = client.send(request3, HttpResponse.BodyHandlers.ofString());
            String responseText3 = response3.body();
            LOGGER.debug("responseText3 {}", responseText3);
            assertEquals("_x_ RestGet1 hello11 name test3", responseText3);
        } catch (IOException | InterruptedException e) {
            throw new RuntimeException(e);
        }
        server.stop();
    }

    @Test
    public void ItRestTest4() throws URISyntaxException {
        AnnotationsPlugin annotationsPlugin = new AnnotationsPlugin().
                addPackage("org.obapanel.javalin.annotations.util.integration.restGet").
                withCreator( clazz -> {
                    if (clazz.equals(RestGet1.class)) {
                        return new RestGet1("_x_ ");
                    } else {
                        return null;
                    }
                });
        Javalin server = Javalin.create( config -> {
            config.registerPlugin(annotationsPlugin);
        });
        server.start(8080);

        try {
            HttpClient client = HttpClient.newHttpClient();
            HttpRequest request4 = HttpRequest.newBuilder()
                    .uri(new URI("http://localhost:8080/hello11?name=test4"))
                    .GET().build();
            HttpResponse<String> response4 = client.send(request4, HttpResponse.BodyHandlers.ofString());
            String responseText4 = response4.body();
            LOGGER.debug("responseText4 {}", responseText4);
            assertEquals("_x_ RestGet1 hello11 name test4", responseText4);
        } catch (IOException | InterruptedException e) {
            throw new RuntimeException(e);
        }
        server.stop();
    }

    @Test
    public void ItRestTest5() throws URISyntaxException {
        Javalin server = Javalin.create( config -> {
            config.registerPlugin(new AnnotationsPlugin(annotationsConfig -> {
                annotationsConfig.addClass(RestGet1.class);
            }));
        }).start(8080);

        try {
            HttpClient client = HttpClient.newHttpClient();
            HttpRequest request5 = HttpRequest.newBuilder()
                    .uri(new URI("http://localhost:8080/hello11?name=test5"))
                    .GET().build();
            HttpResponse<String> response5 = client.send(request5, HttpResponse.BodyHandlers.ofString());
            String responseText5 = response5.body();
            LOGGER.debug("responseText5 {}", responseText5);
            assertEquals("RestGet1 hello11 name test5", responseText5);
        } catch (IOException | InterruptedException e) {
            throw new RuntimeException(e);
        }
        server.stop();
    }

}
