# javalin-annotations-util

Annotations to import REST handlers into a Javalin server automatically.  
It has a complete set of more than 40 tests to ensure it works well.  

Small and quick, sadly uses reflection.

This project uses Java17+ and Javalin7+  

There are others, more complex project you can use, like  [ajave](https://avaje.io/http/) or [javalin routing extensions](https://javalin.github.io/javalin-routing-extensions/)


Made with my fingertips, and some assistance from Google Gemini for the test.


## Introduction

You don't have to imagine, just do this in a method and add the instance/class/package to Javalin.

  

Define your services in a class
```java
package hello.world;

public class HelloWorld {
    

    @Get(path = "helloWorld")
    public void helloWorld(Context ctx) {...}
}
```
  
And add the plugin
```java
package hello.world;

public class MainServer {
    

    public void executeServer() {
        Javalin server = Javalin.create( config -> {
            config.registerPlugin(new AnnotationsPlugin(annotationsConfig -> {
                annotationsConfig.addInstance(new HelloWorld());
            }));
        }).start(8080);
        
    }
}
```

## How to use the plugin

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

    public void createServer_ModeThreeOtherWay() {
        AnnotationsPlugin annotationsPlugin = new AnnotationsPlugin(annotationsConfig -> {
            annotationsConfig.addPackage("hello.world");
        });
        Javalin server = Javalin.create( config -> {
            config.registerPlugin(annotationsPlugin);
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

    public void createServer_ModeOneButOtherWayCanChainCalls() {
        AnnotationsPlugin annotationsPlugin = new AnnotationsPlugin().
                addInstances(new HelloWorld("Hi"), new HelloWorld("Hello"));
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

- You can add instances, classes or packages; one by one, in group or in a list.
- You can add to the AnnotationsPlugin object directly or to the configuration of the plugin.
- You can create first the plugin and add to the server, or create the plugin within the server.
- You can create a server with the AnnotationsPlugin object directly (obviously included)

## Annotations

The annotations are Get / Post / Put / Patch / Delete, referring to the same REST methods.   
The method must be public, return nothing and accept only the Context as the one parameter.  

You can use path variables like "/get/{id}", of course !

```java
    static class MultiAnnotated {
        @Get(path = "/get") public void get(Context ctx) {}
        @Post(path = "/post") public void post(Context ctx) {}
        @Put(path = "/put") public void put(Context ctx) {}
        @Patch(path = "/patch") public void patch(Context ctx) {}
        @Delete(path = "/delete") public void delete(Context ctx) {}
    }
```

You can use the ApiPath annotation to have a common pre-path to all methods in a class.   

```java
    @ApiPath(path = "/apis")
    static class MultiAnnotatedClassWithPath {
        @Get(path = "/get") public void get(Context ctx) {}
        @Post(path = "/post") public void post(Context ctx) {}
        @Put(path = "/put") public void put(Context ctx) {}
        @Patch(path = "/patch") public void patch(Context ctx) {}
        @Delete(path = "/delete") public void delete(Context ctx) {}
    }
```


## Class addition

When you add a package, or many, it searches all the classes in this package.    
Only classes with Get / Post / Put / Patch / Delete are added.  

Same when you add a class or an instance (or multiple ones); its only binded if annotated methods are present.

Classes added or derived from packages must:
- Have an empty constructor 
OR
- Be created in the withCreator configuration lambda

```java
    public void createServer_ModeThreeOtherWay() {
        AnnotationsPlugin annotationsPlugin = new AnnotationsPlugin(annotationsConfig -> {
            annotationsConfig.addPackage("hello.world");
            annotationsConfig.withCreator( clazz -> {
                if (clazz.equals(HelloWorld.class)) {
                    return new HelloWorld(helloWorldDAO); // This instance of the class will be bind
                } else {
                    return null; // When return null, a new instance with the default empty constructor the next step
                }
            });
        });
        Javalin server = Javalin.create( config -> {
            config.registerPlugin(annotationsPlugin);
        }).start(8080);
    }

```