package org.obapanel.javalin.annotations.util.integration.restTest;

import io.javalin.http.Context;
import org.obapanel.javalin.annotations.util.Delete;
import org.obapanel.javalin.annotations.util.Get;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class RestDelete {

    private static final Logger LOGGER = LoggerFactory.getLogger(RestDelete.class);


    @Delete(path = "helloDeleteName/{name}")
    public void helloDeleteName(Context ctx) {
        String result = "RestDelete hello " + ctx.pathParam("name");
        LOGGER.debug("helloDelete result: {}", result);
        ctx.result(result);
    }

}
