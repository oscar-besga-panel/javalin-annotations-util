package org.obapanel.javalin.annotations.util;


import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Annotation for GET method
 * Seen in https://www.baeldung.com/java-custom-annotation
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface Get {

    /**
     * Path to GET method
     * @return String
     */
    String path() default "";

}
