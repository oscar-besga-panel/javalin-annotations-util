package org.obapanel.javalin.annotations.util;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;
import java.util.function.Function;

import static org.junit.jupiter.api.Assertions.*;

class AnnotationsPluginConfigTest {

    private AnnotationsPluginConfig config;

    @BeforeEach
    void setUp() {
        config = new AnnotationsPluginConfig();
    }

    @Test
    void testAddPackage() {
        config.addPackage("com.example.package1");
        assertEquals(1, config.getPackages().size());
        assertEquals("com.example.package1", config.getPackages().get(0));
    }

    @Test
    void testAddPackagesVarargs() {
        config.addPackages("com.example.package1", "com.example.package2");
        assertEquals(2, config.getPackages().size());
        assertTrue(config.getPackages().containsAll(Arrays.asList("com.example.package1", "com.example.package2")));
    }

    @Test
    void testAddPackagesCollection() {
        List<String> packages = Arrays.asList("com.example.package1", "com.example.package2");
        config.addPackages(packages);
        assertEquals(2, config.getPackages().size());
        assertTrue(config.getPackages().containsAll(packages));
    }

    @Test
    @SuppressWarnings("rawtypes")
    void testAddClass() {
        config.addClass(String.class);
        assertEquals(1, config.getClasses().size());
        assertEquals(String.class, config.getClasses().get(0));
    }

    @Test
    @SuppressWarnings("rawtypes")
    void testAddClassesVarargs() {
        config.addClasses(String.class, Integer.class);
        assertEquals(2, config.getClasses().size());
        assertTrue(config.getClasses().containsAll(Arrays.asList(String.class, Integer.class)));
    }

    @Test
    @SuppressWarnings("rawtypes")
    void testAddClassesCollection() {
        List<Class> classes = Arrays.asList(String.class, Integer.class);
        config.addClasses(classes);
        assertEquals(2, config.getClasses().size());
        assertTrue(config.getClasses().containsAll(classes));
    }

    @Test
    void testAddInstance() {
        Object instance = new Object();
        config.addInstance(instance);
        assertEquals(1, config.getInstances().size());
        assertSame(instance, config.getInstances().get(0));
    }

    @Test
    void testAddInstancesVarargs() {
        Object obj1 = new Object();
        Object obj2 = new Object();
        config.addInstances(obj1, obj2);
        assertEquals(2, config.getInstances().size());
        assertTrue(config.getInstances().containsAll(Arrays.asList(obj1, obj2)));
    }

    @Test
    void testAddInstancesList() {
        Object obj1 = new Object();
        Object obj2 = new Object();
        List<Object> instances = Arrays.asList(obj1, obj2);
        config.addInstances(instances);
        assertEquals(2, config.getInstances().size());
        assertTrue(config.getInstances().containsAll(instances));
    }

    @Test
    @SuppressWarnings("rawtypes")
    void testWithCreator() {
        Function<Class, Object> creator = clazz -> null;
        config.withCreator(creator);
        assertSame(creator, config.getCreator());
    }

    @Test
    void testChaining() {
        AnnotationsPluginConfig result = config
                .addPackage("pkg")
                .addClass(String.class)
                .addInstance(new Object());
        
        assertSame(config, result);
        assertEquals(1, config.getPackages().size());
        assertEquals(1, config.getClasses().size());
        assertEquals(1, config.getInstances().size());
    }
}
