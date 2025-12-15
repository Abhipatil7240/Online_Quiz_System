package com.example.proquizapp.dto;

public record QuizStartDto(
        int totalQuestions,
        QuestionDto currentQuestion
) {}
