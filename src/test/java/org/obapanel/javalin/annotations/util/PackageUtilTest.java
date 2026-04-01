package org.obapanel.javalin.annotations.util;

import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.obapanel.javalin.annotations.util.PackageUtil.findAllClassesUsingClassLoader;
import static org.obapanel.javalin.annotations.util.PackageUtil.getClassFromPackageAndName;

public class PackageUtilTest {

    private static final Logger LOGGER = LoggerFactory.getLogger(PackageUtilTest.class);


    @Test
    public void getClassTest() {
        Class result1 = getClassFromPackageAndName("PackageUtilTest", "org.obapanel.javalin.annotations.util");
        Class result2 = getClassFromPackageAndName("PackageUtilTest.class", "org.obapanel.javalin.annotations.util");
        assertNotNull(result1);
        assertEquals(this.getClass(), result1);
        assertNotNull(result2);
        assertEquals(this.getClass(), result2);
    }

    @Test
    public void findAllClassesUsingClassLoaderTest() {
        Set<Class> result = findAllClassesUsingClassLoader("org.obapanel.javalin.annotations.util");
        assertNotNull(result);
        assertFalse(result.isEmpty());
        assertTrue(result.contains(PackageUtilTest.class));
    }

}
