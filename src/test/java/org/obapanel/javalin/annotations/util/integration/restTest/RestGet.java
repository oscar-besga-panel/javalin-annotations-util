package org.obapanel.javalin.annotations.util.integration.restTest;

import io.javalin.http.Context;
import org.obapanel.javalin.annotations.util.Get;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class RestGet {

    private static final Logger LOGGER = LoggerFactory.getLogger(RestGet.class);

    @Get(path = "helloGet/")
    public void helloGet(Context ctx) {
        String result = "RestGet hello " + ctx.queryParam("name");
        LOGGER.debug("helloGet result: {}", result);
        ctx.result(result);
    }

    @Get(path = "helloGetName/{name}")
    public void helloGetName(Context ctx) {
        String result = "RestGet hello " + ctx.pathParam("name");
        LOGGER.debug("helloGet result: {}", result);
        ctx.result(result);
    }

}
