package com.lukedev90.medassistant.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Builder;

@Builder
public record ChatRequest(
        @NotBlank(message = "El prompt no puede estar vacio")
        String prompt,
        String model
) {
}
