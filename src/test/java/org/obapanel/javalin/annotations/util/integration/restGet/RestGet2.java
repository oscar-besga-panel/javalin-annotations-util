package org.obapanel.javalin.annotations.util.integration.restGet;

import io.javalin.http.Context;
import org.obapanel.javalin.annotations.util.Get;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class RestGet2 {

    private static final Logger LOGGER = LoggerFactory.getLogger(RestGet2.class);

    private final String prefix;

    public RestGet2() {
        this("");
    }

    public RestGet2(String prefix) {
        this.prefix = prefix;
    }

    @Get(path = "hello22")
    public void hello22(Context ctx) {
        String result = prefix + "RestGet2 hello22 name " + ctx.queryParam("name");
        LOGGER.debug("hello22 result {}", result);
        ctx.result(result);
    }

}
