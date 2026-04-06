package org.obapanel.javalin.annotations.util.integration.restPath;

import io.javalin.http.Context;
import org.obapanel.javalin.annotations.util.ApiPath;
import org.obapanel.javalin.annotations.util.Get;
import org.obapanel.javalin.annotations.util.Post;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@ApiPath(path ="withPath/")
public class RestWithPath {

    private static final Logger LOGGER = LoggerFactory.getLogger(RestWithPath.class);

    @Get(path = "helloGet/")
    public void helloGet(Context ctx) {
        String result = "RestGet wip hello " + ctx.queryParam("name");
        LOGGER.debug("helloGet wip result: {}", result);
        ctx.result(result);
    }

    @Get(path = "helloGetName/{name}")
    public void helloGetName(Context ctx) {
        String result = "RestGet wip name hello " + ctx.pathParam("name");
        LOGGER.debug("helloGet wip name result: {}", result);
        ctx.result(result);
    }


    @Post(path = "helloPost/")
    public void helloPost(Context ctx) {
        String result = "RestPost wip hello " + ctx.formParam("name");
        LOGGER.debug("helloPost wip result {}", result);
        ctx.result(result);
    }

}
