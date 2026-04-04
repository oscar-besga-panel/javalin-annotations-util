package org.obapanel.javalin.annotations.util.integration.restTest;

import io.javalin.http.Context;
import org.obapanel.javalin.annotations.util.Get;
import org.obapanel.javalin.annotations.util.Post;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class RestPost {

    private static final Logger LOGGER = LoggerFactory.getLogger(RestPost.class);

    @Post(path = "helloPost/")
    public void helloPost(Context ctx) {
        String result = "RestPost hello " + ctx.formParam("name");
        LOGGER.debug("helloPost result {}", result);
        ctx.result(result);
    }

}
