package org.obapanel.javalin.annotations.util.integration.restGet;

import io.javalin.http.Context;
import org.obapanel.javalin.annotations.util.Get;
import org.obapanel.javalin.annotations.util.integration.MockHelloDao;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class RestGet2 {

    private static final Logger LOGGER = LoggerFactory.getLogger(RestGet2.class);

    private final String prefix;
    private final MockHelloDao helloController;

    public RestGet2() {
        this("");
    }

    public RestGet2(String prefix) {
        this(prefix, null);
    }

    public RestGet2(MockHelloDao helloController) {
        this("", helloController);
    }

    public RestGet2(String prefix, MockHelloDao helloController) {
        this.prefix = prefix;
        this.helloController = helloController;
    }

    @Get(path = "hello22")
    public void hello22(Context ctx) {
        String result = prefix + "RestGet2 hello22 name " + ctx.queryParam("name");
        LOGGER.debug("hello22 result {}", result);
        ctx.result(result);
    }

    @Get(path = "helloDao")
    public void helloDao(Context ctx) {
        String salutation = helloController.retrieveSalutation(ctx.queryParam("name"));
        String result = prefix + "RestGet2 hello2d " + salutation + " "  + ctx.queryParam("name");
        LOGGER.debug("helloController result {}", result);
        ctx.result(result);
    }

}
