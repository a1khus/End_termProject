package com.team.solar.content;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record ContentPageRequest(
        @NotBlank @Size(max = 100) @Pattern(regexp = "^[a-z0-9]+(-[a-z0-9]+)*$", message = "Use lowercase letters, digits and hyphens") String slug,
        @NotBlank @Size(max = 200) String title,
        @NotBlank @Size(max = 50000) String body,
        boolean published) {
}
