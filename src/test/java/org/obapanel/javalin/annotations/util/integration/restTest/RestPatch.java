package org.obapanel.javalin.annotations.util.integration.restTest;

import io.javalin.http.Context;
import org.obapanel.javalin.annotations.util.Post;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class RestPatch {

    private static final Logger LOGGER = LoggerFactory.getLogger(RestPatch.class);

    @Post(path = "helloPatch/")
    public void helloPut(Context ctx) {
        String result = "RestPatch hello " + ctx.formParam("name");
        LOGGER.debug("helloPatch result {}", result);
        ctx.result(result);
    }

}
