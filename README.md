# javalin-annotations-util
Annotations to import REST handlers into a Javalin server automatically.  


You don't have to imagine, just do this in a method and add the instance/class/package to Javalin.

Small and quick, sadly uses reflection.  

```java

package hello.world;

public class HelloWorld {
    
    
    public HelloWorld() {
        this("Hi");
    }

    public HelloWorld(String salutation) { ... }


    @Get(path = "helloWorld")
    public void helloWorld(Context ctx) {...}
}

```

You can add this automatically... on several ways !


```java
public class Server {

    public void createServer_ModeOne() {
        Javalin server = Javalin.create( config -> {
            config.registerPlugin(new AnnotationsPlugin(annotationsConfig -> {
                annotationsConfig.addInstance(new HelloWorld());
            }));
        }).start(8080);
    }

    public void createServer_ModeOneWithChainMethods() {
        Javalin server = Javalin.create( config -> {
            config.registerPlugin(new AnnotationsPlugin(annotationsConfig -> 
                annotationsConfig.
                        addInstance(new HelloWorld("Hi")).
                        addInstance(new HelloWorld("Hello"))
            ));
        }).start(8080);
    }

    public void createServer_ModeTwo() {
        Javalin server = Javalin.create( config -> {
            config.registerPlugin(new AnnotationsPlugin(annotationsConfig -> {
                annotationsConfig.addClass(HelloWorld.class);
            }));
        }).start(8080);
    }

    public void createServer_ModeThree() {
        Javalin server = Javalin.create( config -> {
            config.registerPlugin(new AnnotationsPlugin(annotationsConfig -> {
                annotationsConfig.addPackage("hello.world");
            }));
        }).start(8080);
    }

    public void createServer_ModeOneButOtherWay() {
        AnnotationsPlugin annotationsPlugin = new AnnotationsPlugin().
                addInstance(new HelloWorld());
        Javalin server = Javalin.create( config -> {
            config.registerPlugin(annotationsPlugin);
        });
        server.start(8080);
    }

    public void createServer_ModeOneButOtherWayCanChainCalls() {
        AnnotationsPlugin annotationsPlugin = new AnnotationsPlugin().
                addInstance(new HelloWorld("Hi")).
                addInstance(new HelloWorld("Hello"));
        Javalin server = Javalin.create( config -> {
            config.registerPlugin(annotationsPlugin);
        });
        server.start(8080);
    }
    
    public void createServer_ModeFourThatIsQuick() {
        Javalin server = new AnnotationsPlugin(annotationsConfig ->
                annotationsConfig.addClass(HelloWorld.class)
            ).createServerWithMe().
                start(8080);
    }

    public void createServer_ModeFiveThatAlsoIsQuick() {
        Javalin server = new AnnotationsPlugin().
                addInstance(new HelloWorld("Hi")).
                createServerWithMe().
                start(8080);
    }

    public void createServer_ModeFiveThatHaveConfig() {
        Javalin server = new AnnotationsPlugin().
                addInstance(new HelloWorld("Hi")).
                createServerWithMe(config -> 
                        config.routes.get("bonjour", ctx -> ctx.response("adeu"))
                ).
                start(8080);
    }
    
}

```
