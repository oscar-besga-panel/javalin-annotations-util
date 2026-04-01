package org.obapanel.javalin.annotations.util;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.function.Function;

public class AnnotationsPluginConfig {



    private final List<String> packages = new ArrayList<>();
    private final List<Class> classes = new ArrayList<>();
    private final List<Object> instances = new ArrayList<>();
    private Function<Class, Object> creator;

    public AnnotationsPluginConfig() {}


    public List<String> getPackages() {
        return packages;
    }

    public List<Class> getClasses() {
        return classes;
    }

    public List<Object> getInstances() {
        return instances;
    }

    public Function<Class, Object> getCreator() {
        return creator;
    }

    public AnnotationsPluginConfig addPackage(String name) {
        packages.add(name);
        return this;
    }

    public AnnotationsPluginConfig addPackages(String... names) {
        packages.addAll(Arrays.stream(names).toList());
        return this;
    }

    public AnnotationsPluginConfig addPackages(Collection<String> names) {
        packages.addAll(names);
        return this;
    }

    public AnnotationsPluginConfig addClass(Class classToAdd) {
        classes.add(classToAdd);
        return this;
    }

    public AnnotationsPluginConfig addClasses(Class... classesToAdd) {
        classes.addAll(Arrays.stream(classesToAdd).toList());
        return this;
    }
    public AnnotationsPluginConfig addClasses(Collection<Class> classesToAdd) {
        classes.addAll(classesToAdd);
        return this;
    }

    public AnnotationsPluginConfig addInstance(Object instance) {
        instances.add(instance);
        return this;
    }

    public AnnotationsPluginConfig addInstances(Object... instancesToAdd) {
        instances.addAll(Arrays.stream(instancesToAdd).toList());
        return this;
    }

    public AnnotationsPluginConfig addInstances(List<Object> instancesToAdd) {
        instances.addAll(instancesToAdd);
        return this;
    }

    public AnnotationsPluginConfig withCreator(Function<Class, Object> creator) {
        this.creator = creator;
        return this;
    }

}
