package org.obapanel.javalin.annotations.util;

import io.javalin.Javalin;
import io.javalin.config.JavalinConfig;
import io.javalin.config.JavalinState;
import io.javalin.plugin.Plugin;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Collection;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;

/**
 * Plugin class.
 * Can have a configuration with a lambda or an empty one and then add classes, packages, intances.
 * It applies the configuration on Javalin initalizaton.
 * Can also create a server with this plugin included
 */
public class AnnotationsPlugin extends Plugin<AnnotationsPluginConfig> {

    private static final Logger LOGGER = LoggerFactory.getLogger(AnnotationsPlugin.class);


    /**
     * Creates a plugin with empty configuration
     */
    public AnnotationsPlugin() {
        this(null);
    }

    /**
     * Creates a plugin with given configuration
     */
    public AnnotationsPlugin(Consumer<AnnotationsPluginConfig> pluginConfig) {
        super(pluginConfig, new AnnotationsPluginConfig());

    }

    /**
     * Add a package to the configuration
     * @param name Name of the package
     * @return this
     */
    public AnnotationsPlugin addPackage(String name) {
        this.pluginConfig.addPackage(name);
        return this;
    }

    /**
     * Add many packages to the configuration
     * @param names Names of the packages
     * @return this
     */
    public AnnotationsPlugin addPackages(String... names) {
        this.pluginConfig.addPackages(names);
        return this;
    }

    /**
     * Add many packages to the configuration
     * @param names Names of the packages
     * @return this
     */
    public AnnotationsPlugin addPackages(Collection<String> names) {
        this.pluginConfig.addPackages(names);
        return this;
    }

    /**
     * Add a class to the configuration
     * @param classToAdd Class to add
     * @return this
     */
    @SuppressWarnings("rawtypes")
    public AnnotationsPlugin addClass(Class classToAdd) {
        this.pluginConfig.addClass(classToAdd);
        return this;
    }

    /**
     * Add many classes to the configuration
     * @param classesToAdd Classes to add
     * @return this
     */
    @SuppressWarnings("rawtypes")
    public AnnotationsPlugin addClasses(Class... classesToAdd) {
        this.pluginConfig.addClasses(classesToAdd);
        return this;
    }

    /**
     * Add many classes to the configuration
     * @param classesToAdd Classes to add
     * @return this
     */
    @SuppressWarnings("rawtypes")
    public AnnotationsPlugin addClasses(Collection<Class> classesToAdd) {
        this.pluginConfig.addClasses(classesToAdd);
        return this;
    }

    /**
     * Add an instance to the configuration
     * @param instance Object to add
     * @return this
     */
    public AnnotationsPlugin addInstance(Object instance) {
        this.pluginConfig.addInstance(instance);
        return this;
    }

    /**
     * Add many instances to the configuration
     * @param instancesToAdd Objects to add
     * @return this
     */
    public AnnotationsPlugin addInstances(Object... instancesToAdd) {
        this.pluginConfig.addInstances(instancesToAdd);
        return this;
    }

    /**
     * Add many instances to the configuration
     * @param instancesToAdd Objects to add
     * @return this
     */
    public AnnotationsPlugin addInstances(List<Object> instancesToAdd) {
        this.pluginConfig.addInstances(instancesToAdd);
        return this;
    }

    /**
     * Set a creator function in configuration
     * @param creator Function that get a class type and returns an object (null can be done=
     * @return this
     */
    @SuppressWarnings("rawtypes")
    public AnnotationsPlugin withCreator(Function<Class, Object> creator) {
        this.pluginConfig.withCreator(creator);
        return this;
    }

    @Override
    public void onInitialize(@NotNull JavalinState state) {
        super.onInitialize(state);
        AnnotationPluginProcessor annotationPluginProcessor = new AnnotationPluginProcessor(state, this.pluginConfig);
        annotationPluginProcessor.processAll();
        LOGGER.debug("Annotations plugin processed");
    }

    /**
     * Creates a new Javalin server with this configuration
     * @return Javalin server
     */
    public Javalin createServerWithMe() {
        return Javalin.create( config -> config.registerPlugin(this));
    }

    /**
     * Creates a new Javalin server with this configuration
     * Applies the otherConfig before this configuration
     * @return Javalin server
     */
    public Javalin createServerWithMe(Consumer<JavalinConfig> otherConfig) {
        return Javalin.create( otherConfig.andThen(config -> config.registerPlugin(this)));
    }

    AnnotationsPluginConfig getAnnotationsPluginConfig() {
        return this.pluginConfig;
    }

}
