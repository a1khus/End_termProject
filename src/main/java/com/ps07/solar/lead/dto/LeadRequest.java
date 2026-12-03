package com.ps07.solar.lead.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import org.springframework.util.StringUtils;

public record LeadRequest(
        @NotBlank(message = "Enter your name.")
        @Size(max = 100, message = "Use 100 characters or fewer.")
        String name,
        @NotBlank(message = "Enter your email address.")
        @Email(message = "Enter a valid email address.")
        @Size(max = 254, message = "Use 254 characters or fewer.")
        String email,
        @NotBlank(message = "Enter your phone number.")
        @Pattern(regexp = "(?=(?:[^0-9]*[0-9]){7,15}[^0-9]*$)\\+?[0-9(). -]{1,30}",
                message = "Enter a phone number with 7 to 15 digits.")
        String phone,
        @Size(max = 120, message = "Use 120 characters or fewer.")
        String location,
        @PositiveOrZero(message = "Enter an amount of zero or more.")
        @Digits(integer = 10, fraction = 2, message = "Use up to 10 digits and 2 decimal places.")
        BigDecimal monthlyElectricityBill,
        @PositiveOrZero(message = "Enter an area of zero or more.")
        @Digits(integer = 10, fraction = 2, message = "Use up to 10 digits and 2 decimal places.")
        BigDecimal rooftopArea,
        @Size(max = 2000, message = "Use 2,000 characters or fewer.")
        String message,
        @Size(max = 120, message = "Use an estimate reference of 120 characters or fewer.")
        String estimateId) {

    public LeadRequest {
        name = clean(name);
        email = clean(email);
        phone = clean(phone);
        location = clean(location);
        message = clean(message);
        estimateId = clean(estimateId);
    }

    private static String clean(String value) {
        return StringUtils.hasText(value) ? value.strip() : null;
    }
}
