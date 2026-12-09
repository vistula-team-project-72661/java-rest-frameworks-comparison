package com.vistula.tasks;

import io.micronaut.core.annotation.Introspected;
import io.micronaut.core.annotation.Nullable;
import io.micronaut.serde.annotation.Serdeable;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * JSON body of POST and PUT. Same Jakarta Validation annotations as in
 * Spring Boot and Quarkus; @Introspected lets Micronaut validate the record
 * without reflection.
 */
@Serdeable
@Introspected
public record TaskRequest(
        // @Nullable: a missing title reaches the validator, which answers "title is required"
        @Nullable
        @NotBlank(message = "title is required")
        @Size(max = 100, message = "title must be at most 100 characters")
        String title,

        @Nullable
        @Size(max = 500, message = "description must be at most 500 characters")
        String description,

        @Nullable
        Boolean completed
) {
}
