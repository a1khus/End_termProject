package com.team.solar.lead;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** "website" is a honeypot: the real form must render it hidden and leave it empty. */
public record LeadRequest(
        @NotBlank @Size(max = 100) String name,
        @NotBlank @Email @Size(max = 150) String email,
        @NotBlank @Pattern(regexp = "^[+0-9 ()-]{7,20}$", message = "Invalid phone number") String phone,
        @NotBlank @Size(max = 100) String city,
        @Size(max = 2000) String message,
        Long estimateId,
        String website) {
}
