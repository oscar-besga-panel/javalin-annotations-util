package org.obapanel.javalin.annotations.util;

import io.javalin.apibuilder.ApiBuilder;
import io.javalin.apibuilder.EndpointGroup;
import io.javalin.config.JavalinState;
import io.javalin.config.RoutesConfig;
import io.javalin.http.Context;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

class AnnotationPluginProcessorTest {

    private static final Logger LOGGER = LoggerFactory.getLogger(AnnotationPluginProcessorTest.class);


    private JavalinState state;
    private RoutesConfig routesConfig;
    private AnnotationsPluginConfig config;
    private AnnotationPluginProcessor processor;


    @BeforeEach
    void setUp() {
        state = mock(JavalinState.class);
        routesConfig = mock(RoutesConfig.class);
        when(routesConfig.apiBuilder(any())).thenAnswer( ioc -> {
            ioc.getArgument(0, EndpointGroup.class).addEndpoints();
            return null;
        });
        TestUtils.refectSetValue(state, "routes", routesConfig);
        LOGGER.debug("state.routes current value {}", state.routes);
        config = mock(AnnotationsPluginConfig.class);
        processor = new AnnotationPluginProcessor(state, config);
    }

    @Test
    void testPreCheckClass() {
        assertTrue(AnnotationPluginProcessor.preCheckClass(AnnotatedClass.class));
        assertFalse(AnnotationPluginProcessor.preCheckClass(NotAnnotatedClass.class));
    }

    @Test
    void testProcessPackages() {
        try (MockedStatic<ApiBuilder> apiBuilder = Mockito.mockStatic(ApiBuilder.class)) {
            apiBuilder.when(() -> ApiBuilder.path(anyString(), any())).thenAnswer(ioc -> {
                ioc.getArgument(1, EndpointGroup.class).addEndpoints();
                return null;
            });
            when(config.getPackages()).thenReturn(Collections.singletonList("org.obapanel.javalin.annotations.util"));
            processor.processPackages(config.getPackages());
        }
    }

    @Test
    void testProcessClasses() {
        processor.processClasses(Collections.singletonList(AnnotatedClass.class));
        verify(state.routes, atLeastOnce()).get(eq("/test"), any());
    }

    @Test
    void testProcessInstances() {
        AnnotatedClass instance = new AnnotatedClass();
        processor.processInstances(Collections.singletonList(instance));
        verify(state.routes, atLeastOnce()).get(eq("/test"), any());
    }

    @Test
    void testProcessClassWithCustomCreator() {
        AnnotatedClass instance = new AnnotatedClass();
        when(config.getCreator()).thenReturn(clazz -> instance);

        processor.processClass(AnnotatedClass.class);

        verify(state.routes).get(eq("/test"), any());
        verify(config, atLeastOnce()).getCreator();
    }

    @Test
    void testProcessInstanceWithPath() {
        try (MockedStatic<ApiBuilder> apiBuilder = Mockito.mockStatic(ApiBuilder.class)) {
            apiBuilder.when(() -> ApiBuilder.path(anyString(), any())).thenAnswer( ioc -> {
                ioc.getArgument(1, EndpointGroup.class).addEndpoints();
                return null;
            });
            WithPathAnnotatedClass instance = new WithPathAnnotatedClass();
            processor.processInstance(instance);
            verify(state.routes, times(1)).apiBuilder(any());
            apiBuilder.verify(() -> ApiBuilder.path(eq("/api"), any()), times(1));
            apiBuilder.verify(() -> ApiBuilder.get(eq("/test"), any()), times(1));
        }
    }

    @Test
    void testProcessAllMethods() {
        processor.processClasses(Collections.singletonList(MultiAnnotatedClass.class));
        verify(state.routes).get(eq("/get"), any());
        verify(state.routes).post(eq("/post"), any());
        verify(state.routes).put(eq("/put"), any());
        verify(state.routes).patch(eq("/patch"), any());
        verify(state.routes).delete(eq("/delete"), any());
    }

    @Test
    void testProcessAllMethodsWithPath() {
        try (MockedStatic<ApiBuilder> apiBuilder = Mockito.mockStatic(ApiBuilder.class)) {
            apiBuilder.when(() -> ApiBuilder.path(anyString(), any())).thenAnswer(ioc -> {
                ioc.getArgument(1, EndpointGroup.class).addEndpoints();
                return null;
            });
            processor.processClasses(Collections.singletonList(MultiAnnotatedClassWithPath.class));
            verify(state.routes, times(1)).apiBuilder(any());
            apiBuilder.verify(() -> ApiBuilder.path(eq("/apis"), any()), times(1));
            apiBuilder.verify(() -> ApiBuilder.get(eq("/get"), any()), times(1));
            apiBuilder.verify(() -> ApiBuilder.post(eq("/post"), any()), times(1));
            apiBuilder.verify(() -> ApiBuilder.put(eq("/put"), any()), times(1));
            apiBuilder.verify(() -> ApiBuilder.patch(eq("/patch"), any()), times(1));
            apiBuilder.verify(() -> ApiBuilder.delete(eq("/delete"), any()), times(1));
        }
    }

//    @Test
//    void testProcessClassWithException() {
//        assertThrows(RuntimeException.class, () ->
//                processor.processClass(PrivateConstructorClass.class)
//        );
//    }

    static class AnnotatedClass {
        @Get(path = "/test")
        public void testGet(Context ctx) {}
    }

    static class NotAnnotatedClass {
        public void noAnnotation(Context ctx) {}
    }

    @ApiPath(path = "/api")
    static class WithPathAnnotatedClass {
        @Get(path = "/test")
        public void testGet(Context ctx) {}
    }

    static class MultiAnnotatedClass {
        @Get(path = "/get") public void get(Context ctx) {}
        @Post(path = "/post") public void post(Context ctx) {}
        @Put(path = "/put") public void put(Context ctx) {}
        @Patch(path = "/patch") public void patch(Context ctx) {}
        @Delete(path = "/delete") public void delete(Context ctx) {}
    }

    @ApiPath(path = "/apis")
    static class MultiAnnotatedClassWithPath {
        @Get(path = "/get") public void get(Context ctx) {}
        @Post(path = "/post") public void post(Context ctx) {}
        @Put(path = "/put") public void put(Context ctx) {}
        @Patch(path = "/patch") public void patch(Context ctx) {}
        @Delete(path = "/delete") public void delete(Context ctx) {}
    }

//    static class PrivateConstructorClass {
//        private PrivateConstructorClass() {}
//        @Get(path = "/test") public void test(Context ctx) {}
//    }

}
