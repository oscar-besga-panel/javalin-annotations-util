package org.obapanel.javalin.annotations.util;

import io.javalin.Javalin;
import io.javalin.config.JavalinConfig;
import io.javalin.config.JavalinState;
import io.javalin.config.RoutesConfig;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedConstruction;

import java.util.Collections;
import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AnnotationsPluginTest {

    private AnnotationsPlugin plugin;

    @BeforeEach
    void setUp() {
        plugin = new AnnotationsPlugin();
    }

    @Test
    void testConstructorWithLambda() {
        Consumer<AnnotationsPluginConfig> configConsumer = config -> config.addPackage("test.pkg");
        AnnotationsPlugin customPlugin = new AnnotationsPlugin(configConsumer);
        // The config is applied during construction in the superclass (Plugin)
        assertTrue(customPlugin.getAnnotationsPluginConfig().getPackages().contains("test.pkg"));
    }

    @Test
    void testDelegateMethods() {
        plugin.addPackage("pkg")
              .addPackages("pkg1", "pkg2")
              .addPackages(Collections.singletonList("pkg3"))
              .addClass(String.class)
              .addClasses(Integer.class, Double.class)
              .addClasses(Collections.singletonList(Float.class))
              .addInstance("inst")
              .addInstances("inst1", "inst2")
              .addInstances(Collections.singletonList("inst3"))
              .withCreator(clazz -> null);

        assertEquals(4, plugin.getAnnotationsPluginConfig().getPackages().size());
        assertEquals(4, plugin.getAnnotationsPluginConfig().getClasses().size());
        assertEquals(4, plugin.getAnnotationsPluginConfig().getInstances().size());
        assertNotNull(plugin.getAnnotationsPluginConfig().getCreator());
    }

    @Test
    void testOnInitialize() {
        JavalinState state = mock(JavalinState.class);
        RoutesConfig routesConfig = mock(RoutesConfig.class);
        TestUtils.refectSetValue(state, "routes", routesConfig);

        try (MockedConstruction<AnnotationPluginProcessor> mocked = mockConstruction(AnnotationPluginProcessor.class)) {
            plugin.onInitialize(state);

            assertEquals(1, mocked.constructed().size());
            AnnotationPluginProcessor processor = mocked.constructed().get(0);
            verify(processor).processAll();
        }
    }

    @Test
    void testCreateServerWithMe() {
        Javalin server = plugin.createServerWithMe();
        assertNotNull(server);
        // We can't easily verify the plugin registration without more complex mocking of Javalin internals,
        // but we ensure it doesn't crash and returns a server.
    }

    @Test
    void testCreateServerWithMeWithOtherConfig() {
        Consumer<JavalinConfig> otherConfig = config -> {};
        Javalin server = plugin.createServerWithMe(otherConfig);
        assertNotNull(server);
    }

}
