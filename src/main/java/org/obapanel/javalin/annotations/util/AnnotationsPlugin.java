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
 * Seen in https://www.baeldung.com/java-custom-annotation
 */
public class AnnotationsPlugin extends Plugin<AnnotationsPluginConfig> {

    private static final Logger LOGGER = LoggerFactory.getLogger(AnnotationsPlugin.class);


    public AnnotationsPlugin() {
        this(null);
    }

    public AnnotationsPlugin(Consumer<AnnotationsPluginConfig> pluginConfig) {
        super(pluginConfig, new AnnotationsPluginConfig());

    }

    public AnnotationsPlugin addPackage(String name) {
        this.pluginConfig.addPackage(name);
        return this;
    }

    public AnnotationsPlugin addPackages(String... names) {
        this.pluginConfig.addPackages(names);
        return this;
    }

    public AnnotationsPlugin addPackages(Collection<String> names) {
        this.pluginConfig.addPackages(names);
        return this;
    }

    @SuppressWarnings("rawtypes")
    public AnnotationsPlugin addClass(Class classToAdd) {
        this.pluginConfig.addClass(classToAdd);
        return this;
    }

    @SuppressWarnings("rawtypes")
    public AnnotationsPlugin addClasses(Class... classesToAdd) {
        this.pluginConfig.addClasses(classesToAdd);
        return this;
    }
    @SuppressWarnings("rawtypes")
    public AnnotationsPlugin addClasses(Collection<Class> classesToAdd) {
        this.pluginConfig.addClasses(classesToAdd);
        return this;
    }

    public AnnotationsPlugin addInstance(Object instance) {
        this.pluginConfig.addInstance(instance);
        return this;
    }

    public AnnotationsPlugin addInstances(Object... instancesToAdd) {
        this.pluginConfig.addInstances(instancesToAdd);
        return this;
    }

    public AnnotationsPlugin addInstances(List<Object> instancesToAdd) {
        this.pluginConfig.addInstances(instancesToAdd);
        return this;
    }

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

}
