package com.vistula.tasks;

import io.micronaut.serde.annotation.Serdeable;

/**
 * A task returned by the API. @Serdeable tells Micronaut to generate the
 * JSON (de)serialization code at compile time instead of using reflection.
 */
@Serdeable
public record Task(Long id, String title, String description, boolean completed) {
}
