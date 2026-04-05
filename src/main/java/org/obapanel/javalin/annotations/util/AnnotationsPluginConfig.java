package org.obapanel.javalin.annotations.util;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.function.Function;

/**
 * Stores the packages, classes and instances to bind
 */
public class AnnotationsPluginConfig {

    private final List<String> packages = new ArrayList<>();
    private final List<Class> classes = new ArrayList<>();
    private final List<Object> instances = new ArrayList<>();
    private Function<Class, Object> creator;


    /**
     * New config
     */
    public AnnotationsPluginConfig() {}

    /**
     * Get all packages
     * @return List
     */
    public List<String> getPackages() {
        return packages;
    }

    /**
     * Get all classes
     * @return List
     */
    @SuppressWarnings("rawtypes")
    public List<Class> getClasses() {
        return classes;
    }

    /**
     * Get all instances
     * @return List
     */
    public List<Object> getInstances() {
        return instances;
    }

    /**
     * Get creator function
     * @return function
     */
    @SuppressWarnings("rawtypes")
    public Function<Class, Object> getCreator() {
        return creator;
    }

    /**
     * Add a package
     * @param name Name of the package
     * @return this
     */
    public AnnotationsPluginConfig addPackage(String name) {
        packages.add(name);
        return this;
    }

    /**
     * Add many packages
     * @param names Names of the packages
     * @return this
     */
    public AnnotationsPluginConfig addPackages(String... names) {
        packages.addAll(Arrays.stream(names).toList());
        return this;
    }

    /**
     * Add many packages
     * @param names Names of the packages
     * @return this
     */
    public AnnotationsPluginConfig addPackages(Collection<String> names) {
        packages.addAll(names);
        return this;
    }

    /**
     * Add many packages
     * @param names Names of the packages
     * @return this
     */
    @SuppressWarnings("rawtypes")
    public AnnotationsPluginConfig addClass(Class classToAdd) {
        classes.add(classToAdd);
        return this;
    }

    /**
     * Add many classes
     * @param classesToAdd Classes to add
     * @return this
     */
    @SuppressWarnings("rawtypes")
    public AnnotationsPluginConfig addClasses(Class... classesToAdd) {
        classes.addAll(Arrays.stream(classesToAdd).toList());
        return this;
    }

    /**
     * Add many classes
     * @param classesToAdd Classes to add
     * @return this
     */
    @SuppressWarnings("rawtypes")
    public AnnotationsPluginConfig addClasses(Collection<Class> classesToAdd) {
        classes.addAll(classesToAdd);
        return this;
    }

    /**
     * Add an instance
     * @param instance Object to add
     * @return this
     */
    public AnnotationsPluginConfig addInstance(Object instance) {
        instances.add(instance);
        return this;
    }

    /**
     * Add many instances
     * @param instancesToAdd Objects to add
     * @return this
     */
    public AnnotationsPluginConfig addInstances(Object... instancesToAdd) {
        instances.addAll(Arrays.stream(instancesToAdd).toList());
        return this;
    }

    /**
     * Add many instances
     * @param instancesToAdd Objects to add
     * @return this
     */
    public AnnotationsPluginConfig addInstances(List<Object> instancesToAdd) {
        instances.addAll(instancesToAdd);
        return this;
    }

    /**
     * Set a creator function
     * @param creator Function that get a class type and returns an object (null can be done=
     * @return this
     */
    public AnnotationsPluginConfig withCreator(Function<Class, Object> creator) {
        this.creator = creator;
        return this;
    }

}
