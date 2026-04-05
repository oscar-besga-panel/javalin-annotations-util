package org.obapanel.javalin.annotations.util;

import io.javalin.apibuilder.ApiBuilder;
import io.javalin.config.JavalinState;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Set;

import static io.javalin.apibuilder.ApiBuilder.path;
import static org.obapanel.javalin.annotations.util.PackageUtil.findAllClassesUsingClassLoader;

/**
 * When the configuration is settled and the plugin is set to Javalin,
 * and the server is initializing,
 * this class binds the configured packages, classes, instances to the routes
 * that their annotating tell,
 */
public class AnnotationPluginProcessor {

    private static final Logger LOGGER = LoggerFactory.getLogger(AnnotationPluginProcessor.class);

    @SuppressWarnings("rawtypes")
    public final static List<Class> ANNOTATIONS = Arrays.asList(Get.class, Post.class, Put.class, Patch.class, Delete.class);

    private final JavalinState state;
    private final AnnotationsPluginConfig config;

    /**
     * Checks if a class has any method with annotation
     * @param clazz Clas to check
     * @return true if it has
     */
    static boolean preCheckClass(Class<?> clazz) {
        return Arrays.stream(clazz.getDeclaredMethods()).
                anyMatch(method ->
                        ANNOTATIONS.stream().anyMatch(method::isAnnotationPresent));
    }

    /**
     * New processor
     * @param state State from Javalin
     * @param config Configuration of plugin
     */
    AnnotationPluginProcessor(JavalinState state, AnnotationsPluginConfig config) {
        this.state = state;
        this.config = config;
    }

    /**
     * Process packages, classes and instances
     */
    void processAll() {
        processPackages(config.getPackages());
        processClasses(config.getClasses());
        processInstances(config.getInstances());
    }


    /**
     * Process packages
     * @param packagesToProcess Packages to process
     */
    @SuppressWarnings({"rawtypes"})
    void processPackages(Collection<String> packagesToProcess) {
        Set<Class> allClasess = findAllClassesUsingClassLoader(packagesToProcess);
        allClasess.forEach(this::processClass);
    }

    /**
     * Process classes
     * @param classesToProcess Classes to process
     */
    @SuppressWarnings("rawtypes")
    void processClasses(Collection<Class> classesToProcess) {
        classesToProcess.forEach(this::processClass);
    }

    /**
     * Process a class, only if it has annotated methods
     * Creates a new instance of the class
     * @param classToProcess Class to process
     */
    @SuppressWarnings({"unchecked", "rawtypes"})
    void processClass(Class classToProcess) {
        if (!preCheckClass(classToProcess)) {
            LOGGER.debug("Class has no annotations {}", classToProcess);
            return;
        }
        try {
            Object objectFromClass = null;
            if (config.getCreator() != null) {
                objectFromClass = config.getCreator().apply(classToProcess);
            }
            if (objectFromClass == null) {
                objectFromClass = classToProcess.getDeclaredConstructor().newInstance();
            }
            processInstance(objectFromClass);
        } catch (InstantiationException | IllegalAccessException | InvocationTargetException | NoSuchMethodException e) {
            LOGGER.error("Error while generating object. Class {}", classToProcess, e);
            throw new RuntimeException("Error while generating object", e);
        } catch (Exception e) {
            LOGGER.error("Error processing class. Class {}", classToProcess, e);
            throw new RuntimeException("Error processing class", e);
        }
    }

    /**
     * Process instances
     * Only if it class has annotated methods
     * @param instancesToProcess List to process
     */
    void processInstances(Collection<Object> instancesToProcess) {
        instancesToProcess.forEach( instanceToProcess -> {
            if (instanceToProcess == null) {
                LOGGER.debug("We do not process null");
            } else if (!preCheckClass(instanceToProcess.getClass())) {
                LOGGER.debug("Class from instance has no annotations {}", instancesToProcess.getClass());
            } else {
                processInstance(instanceToProcess);
            }
        });
    }

    /**
     * Process an instance by looking at its methods
     * @param instanceToProcess
     */
    void processInstance(Object instanceToProcess) {
        Class<?> clazz = instanceToProcess.getClass();
        if (clazz.isAnnotationPresent(ApiPath.class))  {
            processInstanceWithPath(instanceToProcess, clazz);
        } else {
            processInstanceWithoutPath(instanceToProcess, clazz);
        }
    }

    /**
     * Process the class that has an ApiPath annotation
     * Inside a Javalin apiBuilder + path configuration
     * @param instanceToProcess Instance
     * @param clazz Class type
     */
    void processInstanceWithPath(Object instanceToProcess, Class<?> clazz) {
        state.routes.apiBuilder(() -> {
            ApiPath apiPath = clazz.getAnnotation(ApiPath.class);
            path(apiPath.path(), () -> {
                processMethods(instanceToProcess, clazz, true);
            });
        });
    }

    /**
     * Process the class that has not an ApiPath annotation
     * Directly into java routes
     * @param instanceToProcess Instance
     * @param clazz Class type
     */
    void processInstanceWithoutPath(Object instanceToProcess, Class<?> clazz) {
        LOGGER.debug("Process class {} for instance {}", clazz, instanceToProcess);
        processMethods(instanceToProcess, clazz, false);
    }

    /**
     * Process the methods of the class
     * @param instanceToProcess Instance
     * @param clazz Class type
     * @param apiPath if it is inside an api path annotation
     */
    void processMethods(Object instanceToProcess, Class<?> clazz, boolean apiPath) {
        for (Method method : clazz.getDeclaredMethods()) {
            if (method.isAnnotationPresent(Get.class)) {
                addGetToConfiguration(clazz, method, instanceToProcess, apiPath);
            }
            if (method.isAnnotationPresent(Post.class)) {
                addPostToConfiguration(clazz, method, instanceToProcess, apiPath);
            }
            if (method.isAnnotationPresent(Put.class)) {
                addPutToConfiguration(clazz, method, instanceToProcess, apiPath);
            }
            if (method.isAnnotationPresent(Patch.class)) {
                addPatchToConfiguration(clazz, method, instanceToProcess, apiPath);
            }
            if (method.isAnnotationPresent(Delete.class)) {
                addDeleteToConfiguration(clazz, method, instanceToProcess, apiPath);
            }
        }
    }


        /**
         * Binds a methos to a GET route
         * @param clazz Class of instance
         * @param method Method to bind
         * @param instanceToProcess instance to bind
         * @param apiPath if it is inside an api path annotation
         */
    void addGetToConfiguration(Class<?> clazz, Method method, Object instanceToProcess, boolean apiPath) {
        Get getData = method.getAnnotation(Get.class);
        if (apiPath) {
            ApiBuilder.get(getData.path(), ctx -> method.invoke(instanceToProcess, ctx));
        } else {
            state.routes.get(getData.path(), ctx -> method.invoke(instanceToProcess, ctx));
        }
        LOGGER.debug("Get processed for class {} with method {} on path {}", clazz, method, getData.path());
    }

    /**
     * Binds a methos to a POST route
     * @param clazz Class of instance
     * @param method Method to bind
     * @param instanceToProcess instance to bind
     * @param apiPath if it is inside an api path annotation
     */
    void addPostToConfiguration(Class<?> clazz, Method method, Object instanceToProcess, boolean apiPath) {
        Post postData = method.getAnnotation(Post.class);
        if (apiPath) {
            ApiBuilder.post(postData.path(), ctx -> method.invoke(instanceToProcess, ctx));
        } else {
            state.routes.post(postData.path(), ctx -> method.invoke(instanceToProcess, ctx));
        }
        LOGGER.debug("Post processed for class {} with method {} on path {}", clazz, method, postData.path());
    }

    /**
     * Binds a methos to a PUT route
     * @param clazz Class of instance
     * @param method Method to bind
     * @param instanceToProcess instance to bind
     * @param apiPath if it is inside an api path annotation
     */
    void addPutToConfiguration(Class<?> clazz, Method method, Object instanceToProcess, boolean apiPath) {
        Put putData = method.getAnnotation(Put.class);
        if (apiPath) {
            ApiBuilder.put(putData.path(), ctx -> method.invoke(instanceToProcess, ctx));
        } else {
            state.routes.put(putData.path(), ctx -> method.invoke(instanceToProcess, ctx));
        }
        LOGGER.debug("Put processed for class {} with method {} on path {}", clazz, method, putData.path());
    }

    /**
     * Binds a methos to a PATCH route
     * @param clazz Class of instance
     * @param method Method to bind
     * @param instanceToProcess instance to bind
     * @param apiPath if it is inside an api path annotation
     */
    void addPatchToConfiguration(Class<?> clazz, Method method, Object instanceToProcess, boolean apiPath) {
        Patch patchData = method.getAnnotation(Patch.class);
        if (apiPath) {
            ApiBuilder.patch(patchData.path(), ctx -> method.invoke(instanceToProcess, ctx));
        } else {
            state.routes.patch(patchData.path(), ctx -> method.invoke(instanceToProcess, ctx));
        }
        LOGGER.debug("Patch processed for class {} with method {} on path {}", clazz, method, patchData.path());
    }

    /**
     * Binds a methos to a DELETE route
     * @param clazz Class of instance
     * @param method Method to bind
     * @param instanceToProcess instance to bind
     * @param apiPath if it is inside an api path annotation
     */
    void addDeleteToConfiguration(Class<?> clazz, Method method, Object instanceToProcess, boolean apiPath) {
        Delete deleteData = method.getAnnotation(Delete.class);
        if (apiPath) {
            ApiBuilder.delete(deleteData.path(), ctx -> method.invoke(instanceToProcess, ctx));
        } else {
            state.routes.delete(deleteData.path(), ctx -> method.invoke(instanceToProcess, ctx));
        }
        LOGGER.debug("Delete processed for class {} with method {} on path {}", clazz, method, deleteData.path());
    }

}
