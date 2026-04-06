package org.obapanel.javalin.annotations.util;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.*;
import java.util.stream.Collectors;

public class PackageUtil {

    private static final Logger LOGGER = LoggerFactory.getLogger(PackageUtil.class);


    /**
     * Find a class for a collection of packages, refered as strings
     * @param packages List of names
     * @return Set of classes of this packages
     */
    @SuppressWarnings("rawtypes")
    public static Set<Class> findAllClassesUsingClassLoader(Collection<String> packages) {
        Set<Class> allClasses = new HashSet<>();
        for(String packageName: packages) {
            Set<Class> someClasses = findAllClassesUsingClassLoader(packageName);
            allClasses.addAll(someClasses);
        }
        return allClasses;
    }

    /**
     * Find classes from a package name
     * @param packageName Package name
     * @return Set of classes
     */
    @SuppressWarnings("rawtypes")
    public static Set<Class> findAllClassesUsingClassLoader(String packageName) {
        if (packageName == null || packageName.isBlank()) {
            throw new IllegalArgumentException("packageName cannot be null");
        }
        InputStream stream = ClassLoader.getSystemClassLoader()
                .getResourceAsStream(packageName.replaceAll("[.]", "/"));
        BufferedReader reader = new BufferedReader(new InputStreamReader(stream));
        return reader.lines()
                .filter(line -> line.endsWith(".class"))
                .map(line -> getClassFromPackageAndName(line, packageName))
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
    }

    /**
     * From a class and package name, get it Class type
     * @param className Name of the class
     * @param packageName Name of the package
     * @return Class type
     */
    @SuppressWarnings("rawtypes")
    public static Class getClassFromPackageAndName(String className, String packageName) {
        try {
            Class clazz;
            if (className.contains(".")) {
                 clazz = Class.forName(packageName + "."
                        + className.substring(0, className.lastIndexOf('.')));
            } else {
                clazz = Class.forName(packageName + "." + className);
            }
            LOGGER.debug("ClassName {} PackageName {} -> Class {}", className, packageName, clazz);
            return clazz;
        } catch (ClassNotFoundException e) {
            LOGGER.error("Class not found for className {} and packageName {}", className, packageName, e);
        }
        return null;
    }
}
