package com.example.proquizapp.controller;

import com.example.proquizapp.dto.AnswerSubmissionDto;
import com.example.proquizapp.dto.QuestionDto;
import com.example.proquizapp.service.QuizService;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class QuizController {

    private final QuizService quizService;

    @Autowired
    public QuizController(QuizService quizService) {
        this.quizService = quizService;
    }

    @GetMapping("/")
    public String startPage() {
        return "start";
    }

    @PostMapping("/start")
    public String startQuiz() {
        quizService.startQuiz();
        return "redirect:/quiz";
    }

    @GetMapping("/quiz")
    public String quizPage(Model model) {
        if (quizService.isQuizFinished()) {
            return "redirect:/result";
        }
        QuestionDto question = quizService.getCurrentQuestion();
        model.addAttribute("question", question);
        model.addAttribute("questionId", question.id());
        model.addAttribute("currentIndex", quizService.getCurrentIndex());
        model.addAttribute("totalQuestions", quizService.getTotalQuestions());
        model.addAttribute("selectedAnswer", quizService.getSelectedAnswerForCurrent());
        return "quiz";
    }

    @PostMapping("/submit")
    public String submitAnswer(@Valid AnswerSubmissionDto submission) {
        quizService.evaluateAnswer(submission);
        return "redirect:/quiz";
    }

    @PostMapping("/prev")
    public String previousQuestion() {
        quizService.prevQuestion();
        return "redirect:/quiz";
    }

    @GetMapping("/result")
    public String resultPage(Model model) {
        model.addAttribute("score", quizService.getScore());
        model.addAttribute("totalQuestions", quizService.getTotalQuestions());
        return "result";
    }
}
