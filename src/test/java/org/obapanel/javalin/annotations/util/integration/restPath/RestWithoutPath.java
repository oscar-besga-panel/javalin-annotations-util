package org.obapanel.javalin.annotations.util.integration.restPath;

import io.javalin.http.Context;
import org.obapanel.javalin.annotations.util.ApiPath;
import org.obapanel.javalin.annotations.util.Get;
import org.obapanel.javalin.annotations.util.Post;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class RestWithoutPath {

    private static final Logger LOGGER = LoggerFactory.getLogger(RestWithoutPath.class);

    @Get(path = "helloGet/")
    public void helloGet(Context ctx) {
        String result = "RestGet wop hello " + ctx.queryParam("name");
        LOGGER.debug("helloGet wop result: {}", result);
        ctx.result(result);
    }

    @Get(path = "helloGetName/{name}")
    public void helloGetName(Context ctx) {
        String result = "RestGet wop name hello " + ctx.pathParam("name");
        LOGGER.debug("helloGet wop name result: {}", result);
        ctx.result(result);
    }

    @Post(path = "helloPost/")
    public void helloPost(Context ctx) {
        String result = "RestPost wop hello " + ctx.formParam("name");
        LOGGER.debug("helloPost wop result {}", result);
        ctx.result(result);
    }

}
