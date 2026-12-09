package com.vistula.tasks;

/**
 * JSON body of POST and PUT. Javalin has no Bean Validation integration,
 * so the rules are written as plain Java code in validate().
 */
public record TaskRequest(String title, String description, Boolean completed) {

    /** Returns an error message, or null when the request is valid. */
    public String validate() {
        if (title == null || title.isBlank()) {
            return "title is required";
        }
        if (title.length() > 100) {
            return "title must be at most 100 characters";
        }
        if (description != null && description.length() > 500) {
            return "description must be at most 500 characters";
        }
        return null;
    }
}
