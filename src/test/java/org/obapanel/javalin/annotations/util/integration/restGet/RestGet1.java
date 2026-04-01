package org.obapanel.javalin.annotations.util.integration.restGet;

import io.javalin.http.Context;
import org.obapanel.javalin.annotations.util.Get;
import org.obapanel.javalin.annotations.util.integration.ItGetTest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class RestGet1 {

    private static final Logger LOGGER = LoggerFactory.getLogger(RestGet1.class);

    private final String prefix;

    public RestGet1() {
        this("");
    }

    public RestGet1(String prefix) {
        this.prefix = prefix;
    }

    @Get(path = "hello11")
    public void hello11(Context ctx) {
        String result = prefix + "RestGet1 hello11 name " + ctx.queryParam("name");
        LOGGER.debug("hello11 result {}", result);
        ctx.result(result);
    }

}
