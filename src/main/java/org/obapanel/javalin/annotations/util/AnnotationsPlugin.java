package org.obapanel.javalin.annotations.util;

import io.javalin.Javalin;
import io.javalin.config.JavalinConfig;
import io.javalin.config.JavalinState;
import io.javalin.plugin.Plugin;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.*;
import java.util.function.Function;

import static org.obapanel.javalin.annotations.util.PackageUtil.findAllClassesUsingClassLoader;

/**
 * https://www.baeldung.com/java-custom-annotation
 */
public class AnnotationsPlugin extends Plugin {

    private static final Logger LOGGER = LoggerFactory.getLogger(AnnotationsPlugin.class);

    private final List<String> packages = new ArrayList<>();
    private final List<Class> classes = new ArrayList<>();
    private final List<Object> instances = new ArrayList<>();
    private Function<Class, Object> creator;

    AnnotationsPlugin() {}

    public AnnotationsPlugin addPackage(String name) {
        packages.add(name);
        return this;
    }

    public AnnotationsPlugin addPackages(String... names) {
        packages.addAll(Arrays.stream(names).toList());
        return this;
    }

    public AnnotationsPlugin addPackages(Collection<String> names) {
        packages.addAll(names);
        return this;
    }

    public AnnotationsPlugin addClass(Class classToAdd) {
        classes.add(classToAdd);
        return this;
    }

    public AnnotationsPlugin addClasses(Class... classesToAdd) {
        classes.addAll(Arrays.stream(classesToAdd).toList());
        return this;
    }
    public AnnotationsPlugin addClasses(Collection<Class> classesToAdd) {
        classes.addAll(classesToAdd);
        return this;
    }

    public AnnotationsPlugin addInstance(Object instance) {
        instances.add(instance);
        return this;
    }

    public AnnotationsPlugin addInstances(Object... instancesToAdd) {
        instances.addAll(Arrays.stream(instancesToAdd).toList());
        return this;
    }

    public AnnotationsPlugin addInstances(List<Object> instancesToAdd) {
        instances.addAll(instancesToAdd);
        return this;
    }

    public AnnotationsPlugin withCreator(Function<Class, Object> creator) {
        this.creator = creator;
        return this;
    }

    @Override
    public void onInitialize(@NotNull JavalinState state) {
        super.onInitialize(state);
        AnnotationPluginProcessor annotationPluginProcessor;
        if (creator != null) {
            annotationPluginProcessor = new AnnotationPluginProcessor(state, creator);
        } else {
            annotationPluginProcessor = new AnnotationPluginProcessor(state);
        }
        annotationPluginProcessor.processPackages(packages);
        annotationPluginProcessor.processClasses(classes);
        annotationPluginProcessor.processInstances(instances);
    }




}
