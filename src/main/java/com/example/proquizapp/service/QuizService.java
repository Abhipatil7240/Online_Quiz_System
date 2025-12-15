package com.example.proquizapp.service;

import com.example.proquizapp.dto.AnswerSubmissionDto;
import com.example.proquizapp.dto.QuestionDto;
import com.example.proquizapp.entity.Question;
import com.example.proquizapp.exception.ResourceNotFoundException;
import com.example.proquizapp.repository.QuestionRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.context.annotation.SessionScope;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Service
@SessionScope
public class QuizService {

    private final QuestionRepository questionRepository;

    private List<Question> questions = new ArrayList<>();
    private int currentQuestionIndex;
    private int score;
    private List<String> userAnswers = new ArrayList<>();

    @Autowired
    public QuizService(QuestionRepository questionRepository) {
        this.questionRepository = questionRepository;
    }

    public void startQuiz() {
        List<Question> allQuestions = new ArrayList<>(questionRepository.findAll());
        if (allQuestions.isEmpty()) {
            throw new ResourceNotFoundException("No questions available to start the quiz.");
        }
        Collections.shuffle(allQuestions);
        int numberOfQuestions = Math.min(5, allQuestions.size());
        this.questions = new ArrayList<>(allQuestions.subList(0, numberOfQuestions));
        this.currentQuestionIndex = 0;
        this.score = 0;
        this.userAnswers = new ArrayList<>(Collections.nCopies(numberOfQuestions, null));
    }

    public QuestionDto getCurrentQuestion() {
        if (isQuizFinished()) {
            throw new ResourceNotFoundException("Quiz session not found or has ended.");
        }
        return toDto(questions.get(currentQuestionIndex));
    }

    public boolean isQuizFinished() {
        return currentQuestionIndex >= questions.size();
    }

    public void evaluateAnswer(AnswerSubmissionDto submission) {
        if (submission == null) {
            throw new IllegalArgumentException("Submission must not be null");
        }
        if (isQuizFinished()) {
            throw new ResourceNotFoundException("Quiz session not found or has ended.");
        }
        Question current = questions.get(currentQuestionIndex);
        // Optional consistency check: ensure the submitted question matches the current one
        if (submission.questionId() != null && !submission.questionId().equals(current.getId())) {
            // Ignore mismatched question id to prevent tampering
        }
        // Save user's answer for the current question
        if (currentQuestionIndex >= 0 && currentQuestionIndex < userAnswers.size()) {
            userAnswers.set(currentQuestionIndex, submission.answer());
        }
        // Recompute score based on saved answers
        int newScore = 0;
        for (int i = 0; i < userAnswers.size(); i++) {
            String ans = userAnswers.get(i);
            if (ans == null) continue;
            String expected = questions.get(i).getRightAnswer();
            if (expected != null && expected.trim().equalsIgnoreCase(ans.trim())) {
                newScore++;
            }
        }
        this.score = newScore;
        // Move to next question
        currentQuestionIndex++;
    }

    public int getScore() {
        return score;
    }

    public int getTotalQuestions() {
        return questions.size();
    }

    public int getCurrentIndex() {
        return currentQuestionIndex + 1; // 1-based for display
    }

    public void prevQuestion() {
        if (currentQuestionIndex > 0) {
            currentQuestionIndex--;
        }
    }

    public String getSelectedAnswerForCurrent() {
        if (isQuizFinished()) {
            return null;
        }
        if (currentQuestionIndex >= 0 && currentQuestionIndex < userAnswers.size()) {
            return userAnswers.get(currentQuestionIndex);
        }
        return null;
    }

    private static QuestionDto toDto(Question q) {
        if (q == null) return null;
        return new QuestionDto(
                q.getId(),
                q.getQuestionTitle(),
                q.getOption1(),
                q.getOption2(),
                q.getOption3(),
                q.getOption4()
        );
    }
}
