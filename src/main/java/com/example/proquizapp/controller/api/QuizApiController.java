package com.example.proquizapp.controller.api;

import com.example.proquizapp.dto.AnswerSubmissionDto;
import com.example.proquizapp.dto.QuestionDto;
import com.example.proquizapp.dto.QuizResultDto;
import com.example.proquizapp.dto.QuizStartDto;
import com.example.proquizapp.dto.QuizSubmitDto;
import com.example.proquizapp.service.QuizService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(value = "/api", produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Quiz API", description = "REST endpoints for starting a quiz, answering questions, and viewing results")
@SecurityRequirement(name = "basicAuth")
public class QuizApiController {

    private final QuizService quizService;

    @Autowired
    public QuizApiController(QuizService quizService) {
        this.quizService = quizService;
    }

    @Operation(summary = "Start a new quiz", description = "Randomly selects 5 questions and resets the quiz state for the current session")
    @PostMapping("/quiz/start")
    public QuizStartDto startQuiz() {
        quizService.startQuiz();
        return new QuizStartDto(quizService.getTotalQuestions(), quizService.getCurrentQuestion());
    }

    @Operation(summary = "Get current question", description = "Returns the current question for the active quiz session")
    @GetMapping("/quiz/current")
    public QuestionDto getCurrentQuestion() {
        return quizService.getCurrentQuestion();
    }

    @Operation(summary = "Submit an answer", description = "Submits an answer for the current question, increments the index, and returns the next question if available")
    @PostMapping(value = "/quiz/submit", consumes = MediaType.APPLICATION_FORM_URLENCODED_VALUE)
    public QuizSubmitDto submitAnswerForm(@Valid AnswerSubmissionDto submission) {
        quizService.evaluateAnswer(submission);
        boolean over = quizService.isQuizFinished();
        QuestionDto next = over ? null : quizService.getCurrentQuestion();
        return new QuizSubmitDto(over, quizService.getScore(), quizService.getTotalQuestions(), next);
    }

    @Operation(summary = "Submit an answer (JSON)", description = "Submits an answer using JSON body")
    @PostMapping(value = "/quiz/submit", consumes = MediaType.APPLICATION_JSON_VALUE)
    public QuizSubmitDto submitAnswerJson(@Valid @RequestBody AnswerSubmissionDto submission) {
        quizService.evaluateAnswer(submission);
        boolean over = quizService.isQuizFinished();
        QuestionDto next = over ? null : quizService.getCurrentQuestion();
        return new QuizSubmitDto(over, quizService.getScore(), quizService.getTotalQuestions(), next);
    }

    @Operation(summary = "Get quiz result", description = "Returns the final score and total questions for the current quiz session")
    @GetMapping("/quiz/result")
    public QuizResultDto getResult() {
        return new QuizResultDto(quizService.getScore(), quizService.getTotalQuestions());
    }
}
