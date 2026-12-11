package com.ark.investmentmanagement.web.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record InvestorRequest(
        @NotBlank(message = "Investor name is required")
        @Size(max = 150, message = "Investor name must be 150 characters or fewer")
        String name,

        @NotBlank(message = "Investor email is required")
        @Email(message = "Investor email must be valid")
        @Size(max = 180, message = "Investor email must be 180 characters or fewer")
        String email
) {}
