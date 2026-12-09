package com.vistula.tasks;

import io.micronaut.runtime.Micronaut;

/** Entry point: starts the Micronaut application context and the Netty HTTP server. */
public class Application {

    public static void main(String[] args) {
        Micronaut.run(Application.class, args);
    }
}
