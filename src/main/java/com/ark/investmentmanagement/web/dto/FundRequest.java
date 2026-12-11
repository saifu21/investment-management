package com.ark.investmentmanagement.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record FundRequest(
        @NotBlank(message = "Fund name is required")
        @Size(max = 150, message = "Fund name must be 150 characters or fewer")
        String name,

        @NotBlank(message = "Fund code is required")
        @Size(max = 32, message = "Fund code must be 32 characters or fewer")
        String code,

        @Pattern(regexp = "^[A-Za-z]{3}$", message = "Currency must be a 3-letter ISO code")
        String currency
) {}
