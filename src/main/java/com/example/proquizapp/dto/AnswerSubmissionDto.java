package com.example.proquizapp.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record AnswerSubmissionDto(
        @NotNull Integer questionId,
        @NotBlank String answer
) {}
