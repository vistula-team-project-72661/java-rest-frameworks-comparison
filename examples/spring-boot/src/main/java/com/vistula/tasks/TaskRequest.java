package com.vistula.tasks;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * JSON body of POST and PUT. The rules are declared with Bean Validation
 * annotations and checked by Spring when the controller parameter has @Valid.
 */
public record TaskRequest(
        @NotBlank(message = "title is required")
        @Size(max = 100, message = "title must be at most 100 characters")
        String title,

        @Size(max = 500, message = "description must be at most 500 characters")
        String description,

        Boolean completed
) {
}
