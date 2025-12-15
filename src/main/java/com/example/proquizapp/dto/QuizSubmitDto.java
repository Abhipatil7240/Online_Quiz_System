package com.example.proquizapp.dto;

public record QuizSubmitDto(
        boolean quizOver,
        int score,
        int totalQuestions,
        QuestionDto nextQuestion
) {}
