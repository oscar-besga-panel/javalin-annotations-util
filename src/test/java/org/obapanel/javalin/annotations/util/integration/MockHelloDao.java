package org.obapanel.javalin.annotations.util.integration;

import java.util.HashMap;
import java.util.Map;

public class MockHelloDao {

    private final Map<String, String> data = new HashMap<>();

    public MockHelloDao() {

    }

    public void addSalutation(String name, String salutation) {
        data.put(name, salutation);
    }

    public String retrieveSalutation(String name) {
        return data.computeIfAbsent(name, k -> "hello " + k );
    }
}
