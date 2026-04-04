package org.obapanel.javalin.annotations.util.integration.restGet;

import io.javalin.http.Context;
import org.obapanel.javalin.annotations.util.Get;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class RestGet3 {

    private static final Logger LOGGER = LoggerFactory.getLogger(RestGet3.class);

    private final String prefix;

    private RestGet3() {
        this("");
    }

    private RestGet3(String prefix) {
        this.prefix = prefix;
    }

    public void hello33(Context ctx) {
        String result = prefix + "RestGet1 hello11 name " + ctx.queryParam("name");
        LOGGER.debug("hello11 result {}", result);
        ctx.result(result);
    }

}
