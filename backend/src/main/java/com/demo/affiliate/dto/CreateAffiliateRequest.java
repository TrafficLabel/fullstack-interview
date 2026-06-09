package com.demo.affiliate.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateAffiliateRequest(
    @NotBlank @Size(min = 1, max = 255) String name,
    @NotBlank @Email @Size(max = 255) String email
) {}
