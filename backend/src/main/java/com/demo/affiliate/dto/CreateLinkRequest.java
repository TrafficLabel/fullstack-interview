package com.demo.affiliate.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CreateLinkRequest(
    @NotBlank @Size(min = 1, max = 255) String name,
    @NotBlank @Size(max = 2048) @Pattern(regexp = "^https?://.*") String targetUrl
) {}
