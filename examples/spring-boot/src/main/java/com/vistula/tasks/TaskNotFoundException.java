package com.vistula.tasks;

/** Thrown when a task id does not exist; ApiErrorHandler turns it into 404. */
public class TaskNotFoundException extends RuntimeException {

    public TaskNotFoundException(Long id) {
        super("Task with id " + id + " not found");
    }
}
