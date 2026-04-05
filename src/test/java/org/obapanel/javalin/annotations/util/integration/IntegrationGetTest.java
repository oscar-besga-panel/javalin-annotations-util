package org.obapanel.javalin.annotations.util.integration;

import io.javalin.Javalin;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.obapanel.javalin.annotations.util.AnnotationsPlugin;
import org.obapanel.javalin.annotations.util.integration.restGet.RestGet1;
import org.obapanel.javalin.annotations.util.integration.restGet.RestGet2;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import static io.javalin.apibuilder.ApiBuilder.get;
import static io.javalin.apibuilder.ApiBuilder.path;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class IntegrationGetTest {

    private static final Logger LOGGER = LoggerFactory.getLogger(IntegrationGetTest.class);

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

    String callHttp(String endUri) {
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(new URI(endUri))
                    .GET().build();
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            return response.body();
        } catch (InterruptedException | URISyntaxException | IOException e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    public void ItRestTest0()  {
        AnnotationsPlugin annotationsPlugin = new AnnotationsPlugin().addClass(RestGet1.class);
        server = Javalin.create( config -> {
            config.registerPlugin(annotationsPlugin);
            config.routes.get("x", ctx -> ctx.result("X"));
        });
        server.start(8080);
        String responseTextX = callHttp("http://localhost:8080/x");
        LOGGER.debug("responseTextX {}", responseTextX);
        assertEquals("X", responseTextX);
        server.stop();
    }


    @Test
    public void ItRestTest1()  {
        AnnotationsPlugin annotationsPlugin = new AnnotationsPlugin().addClass(RestGet1.class);
        server = Javalin.create( config ->
            config.registerPlugin(annotationsPlugin)
        );
        server.start(8080);
        String responseText1 = callHttp("http://localhost:8080/hello11?name=test1");
        LOGGER.debug("responseText1 {}", responseText1);
        assertEquals("RestGet1 hello11 name test1", responseText1);
        server.stop();
    }

    @Test
    public void ItRestTest2()  {
        AnnotationsPlugin annotationsPlugin = new AnnotationsPlugin().addPackage("org.obapanel.javalin.annotations.util.integration.restGet");
        server = Javalin.create( config -> {
            config.registerPlugin(annotationsPlugin);
        });
        server.start(8080);
        String responseText21 = callHttp("http://localhost:8080/hello11?name=test21");
        LOGGER.debug("responseText2.1 {}", responseText21);
        String responseText22 = callHttp("http://localhost:8080/hello22?name=test22");
        LOGGER.debug("responseText2.2 {}", responseText22);

        assertEquals("RestGet1 hello11 name test21", responseText21);
        assertEquals("RestGet2 hello22 name test22", responseText22);
        server.stop();
    }

    @Test
    public void ItRestTest3()  {
        AnnotationsPlugin annotationsPlugin = new AnnotationsPlugin().addInstance(new RestGet1("_x_ "));
        server = Javalin.create( config -> {
            config.registerPlugin(annotationsPlugin);
        });
        server.start(8080);
        String responseText3 = callHttp("http://localhost:8080/hello11?name=test3");
        LOGGER.debug("responseText3 {}", responseText3);
        assertEquals("_x_ RestGet1 hello11 name test3", responseText3);
        server.stop();
    }

    @Test
    public void ItRestTest4()  {
        AnnotationsPlugin annotationsPlugin = new AnnotationsPlugin().
                addPackage("org.obapanel.javalin.annotations.util.integration.restGet").
                withCreator( clazz -> {
                    if (clazz.equals(RestGet1.class)) {
                        return new RestGet1("_x_ ");
                    } else {
                        return null;
                    }
                });
        server = Javalin.create( config -> {
            config.registerPlugin(annotationsPlugin);
        });
        server.start(8080);

        String responseText41 = callHttp("http://localhost:8080/hello11?name=test41");
        LOGGER.debug("responseText4.1 {}", responseText41);

        String responseText42 = callHttp("http://localhost:8080/hello22?name=test42");
        LOGGER.debug("responseText4.2 {}", responseText42);

        assertEquals("_x_ RestGet1 hello11 name test41", responseText41);
        assertEquals("RestGet2 hello22 name test42", responseText42);

        server.stop();
    }

    @Test
    public void ItRestTest5()  {
        MockHelloDao helloDao = new MockHelloDao();
        helloDao.addSalutation("Pierre", "Bonjour");
        server = Javalin.create( config -> {
            config.registerPlugin(new AnnotationsPlugin(annotationsConfig -> {
                annotationsConfig.addClass(RestGet1.class);
                annotationsConfig.addInstance(new RestGet2("_y_ ", helloDao));
            }));
        }).start(8080);

        String responseText51 = callHttp("http://localhost:8080/hello11?name=test51");
        LOGGER.debug("responseText51 {}", responseText51);
        assertEquals("RestGet1 hello11 name test51", responseText51);
        String responseText52 = callHttp("http://localhost:8080/hello22?name=test52");
        LOGGER.debug("responseText52 {}", responseText52);
        assertEquals("_y_ RestGet2 hello22 name test52", responseText52);
        String responseText5d = callHttp("http://localhost:8080/helloDao?name=Pierre");
        LOGGER.debug("responseText5d {}", responseText5d);
        assertEquals("_y_ RestGet2 hello2d Bonjour Pierre", responseText5d);

        server.stop();
    }

    @Test
    public void ItRestTest6()  {
        server = new AnnotationsPlugin(annotationsConfig ->
            annotationsConfig.addClass(RestGet1.class)
        ).createServerWithMe().start(8080);

        String responseText6 = callHttp("http://localhost:8080/hello11?name=test6");
        LOGGER.debug("responseText6 {}", responseText6);
        assertEquals("RestGet1 hello11 name test6", responseText6);
        server.stop();
    }

    @Test
    public void ItRestTest7()  {
        server = new AnnotationsPlugin().
                addClass(RestGet1.class).
                createServerWithMe().
                start(8080);
        String responseText7 = callHttp("http://localhost:8080/hello11?name=test7");
        LOGGER.debug("responseText7 {}", responseText7);
        assertEquals("RestGet1 hello11 name test7", responseText7);
        server.stop();
    }

    @Test
    public void ItRestTest8()  {
        server = new AnnotationsPlugin().
                addClass(RestGet1.class).
                createServerWithMe(config ->
                        config.routes.get("/x", ctx -> ctx.result("X"))).
                start(8080);
        String responseText8 = callHttp("http://localhost:8080/hello11?name=test8");
        LOGGER.debug("responseText8 {}", responseText8);
        assertEquals("RestGet1 hello11 name test8", responseText8);
        String responseTextX = callHttp("http://localhost:8080/x");
        LOGGER.debug("responseTextX {}", responseTextX);
        assertEquals("X", responseTextX);
        server.stop();
    }


}
