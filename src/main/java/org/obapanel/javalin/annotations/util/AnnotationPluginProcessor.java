package org.obapanel.javalin.annotations.util;

import io.javalin.apibuilder.ApiBuilder;
import io.javalin.config.JavalinConfig;
import io.javalin.config.JavalinState;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.function.Function;

import static io.javalin.apibuilder.ApiBuilder.get;
import static io.javalin.apibuilder.ApiBuilder.path;
import static org.obapanel.javalin.annotations.util.PackageUtil.findAllClassesUsingClassLoader;

public class AnnotationPluginProcessor {

    private static final Logger LOGGER = LoggerFactory.getLogger(AnnotationPluginProcessor.class);

    public final static List<Class> ANNOTATIONS = Arrays.asList(Get.class, Post.class, Put.class, Patch.class, Delete.class);

    private final JavalinState state;
    private final AnnotationsPluginConfig config;

    static boolean preCheckClass(Class<?> clazz) {
        return Arrays.stream(clazz.getDeclaredMethods()).
                anyMatch(method ->
                        ANNOTATIONS.stream().anyMatch( ann -> method.isAnnotationPresent(ann)));
    }

    AnnotationPluginProcessor(JavalinState state, AnnotationsPluginConfig config ) {
        this.state = state;
        this.config = config;
    }

    void processAll() {
        processPackages(config.getPackages());
        processClasses(config.getClasses());
        processInstances(config.getInstances());
    }


    void processPackages(Collection<String> packagesToProcess) {
        Set<Class> allClasess = findAllClassesUsingClassLoader(packagesToProcess);
        allClasess.forEach(this::processClass);
    }

    void processClasses(Collection<Class> classesToProcess) {
        classesToProcess.forEach(this::processClass);
    }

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

    void processInstance(Object instanceToProcess) {
        Class<?> clazz = instanceToProcess.getClass();
        LOGGER.debug("Process class {} for instance {}", clazz, instanceToProcess);
        for (Method method : clazz.getDeclaredMethods()) {
            if (method.isAnnotationPresent(Get.class)) {
                addGetToConfiguration(clazz, method, instanceToProcess);
            }
            if (method.isAnnotationPresent(Post.class)) {
                addPostToConfiguration(clazz, method, instanceToProcess);
            }
            if (method.isAnnotationPresent(Put.class)) {
                addPutToConfiguration(clazz, method, instanceToProcess);
            }
            if (method.isAnnotationPresent(Patch.class)) {
                addPatchToConfiguration(clazz, method, instanceToProcess);
            }
            if (method.isAnnotationPresent(Delete.class)) {
                addDeleteToConfiguration(clazz, method, instanceToProcess);
            }
        }
    }

    void addGetToConfiguration(Class<?> clazz, Method method, Object instanceToProcess) {
        Get getData = method.getAnnotation(Get.class);
        state.routes.get(getData.path(), ctx -> method.invoke(instanceToProcess, ctx));
        LOGGER.debug("Get processed for class {} with method {} on path {}", clazz, method, getData.path());
    }

    void addPostToConfiguration(Class<?> clazz, Method method, Object instanceToProcess) {
        Post postData = method.getAnnotation(Post.class);
        state.routes.get(postData.path(), ctx -> method.invoke(instanceToProcess, ctx));
        LOGGER.debug("Post processed for class {} with method {} on path {}", clazz, method, postData.path());
    }

    void addPutToConfiguration(Class<?> clazz, Method method, Object instanceToProcess) {
        Put putData = method.getAnnotation(Put.class);
        state.routes.get(putData.path(), ctx -> method.invoke(instanceToProcess, ctx));
        LOGGER.debug("Put processed for class {} with method {} on path {}", clazz, method, putData.path());
    }

    void addPatchToConfiguration(Class<?> clazz, Method method, Object instanceToProcess) {
        Patch patchData = method.getAnnotation(Patch.class);
        state.routes.patch(patchData.path(), ctx -> method.invoke(instanceToProcess, ctx));
        LOGGER.debug("Patch processed for class {} with method {} on path {}", clazz, method, patchData.path());
    }

    void addDeleteToConfiguration(Class<?> clazz, Method method, Object instanceToProcess) {
        Delete deleteData = method.getAnnotation(Delete.class);
        state.routes.delete(deleteData.path(), ctx -> method.invoke(instanceToProcess, ctx));
        LOGGER.debug("Delete processed for class {} with method {} on path {}", clazz, method, deleteData.path());
    }

}
