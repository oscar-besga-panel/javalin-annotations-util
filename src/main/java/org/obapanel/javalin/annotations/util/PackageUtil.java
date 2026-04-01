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


    public static Set<Class> findAllClassesUsingClassLoader(Collection<String> packages) {
        Set<Class> allClasses = new HashSet<>();
        for(String packageName: packages) {
            Set<Class> someClasses = findAllClassesUsingClassLoader(packageName);
            allClasses.addAll(someClasses);
        }
        return allClasses;
    }

    public static Set<Class> findAllClassesUsingClassLoader(String packageName) {
        InputStream stream = ClassLoader.getSystemClassLoader()
                .getResourceAsStream(packageName.replaceAll("[.]", "/"));
        BufferedReader reader = new BufferedReader(new InputStreamReader(stream));
        return reader.lines()
                .filter(line -> line.endsWith(".class"))
                .map(line -> getClassFromPackageAndName(line, packageName))
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
    }

    public static Class getClassFromPackageAndName(String className, String packageName) {
        try {
            if (className.contains(".")) {
                return Class.forName(packageName + "."
                        + className.substring(0, className.lastIndexOf('.')));
            } else {
                return Class.forName(packageName + "." + className);
            }
        } catch (ClassNotFoundException e) {
            LOGGER.error("Class not found for className {} and packageName {}", className, packageName, e);
        }
        return null;
    }
}
