package org.obapanel.javalin.annotations.util.integration.restTest;

import io.javalin.http.Context;
import org.obapanel.javalin.annotations.util.Put;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class RestPut {

    private static final Logger LOGGER = LoggerFactory.getLogger(RestPut.class);

    @Put(path = "helloPut/")
    public void helloPut(Context ctx) {
        String result = "RestPut hello " + ctx.formParam("name");
        LOGGER.debug("helloPut result {}", result);
        ctx.result(result);
    }

}
