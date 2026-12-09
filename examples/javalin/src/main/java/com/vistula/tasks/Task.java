package com.vistula.tasks;

/** A task returned by the API. Jackson turns the record into JSON automatically. */
public record Task(Long id, String title, String description, boolean completed) {
}
