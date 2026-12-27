package edu.psu.ist.quizzle.controller;

import edu.psu.ist.quizzle.api.Quizzle;
import edu.psu.ist.quizzle.core.*;
import edu.psu.ist.quizzle.model.*;
import edu.psu.ist.quizzle.view.QuizView;
import io.github.dt.VList;
import java.nio.file.*;
import java.util.ArrayList;

public final class QuizController {
    private final QuizView view;
    private final Quizzle api;
    private Quiz quiz;
    private VList<Question> remaining = VList.empty();
    private final ArrayList<Response> answers = new ArrayList<>();

    public QuizController(QuizView view, Quizzle api) {
        this.view = view;
        this.api = api;
        view.onLoad(this::load);
        view.onSubmit(this::submit);
    }

    private void load() {
        try {
            String path = view.filePath().strip();
            if (path.isEmpty()) {
                view.problem("Enter a quiz file path.");
                return;
            }
            var result = api.loadQuiz(Path.of(path));
            if (result.isError()) {
                showError(result.getError());
                return;
            }
            quiz = result.get();
        } catch (InvalidPathException e) {
            view.problem(e.getMessage());
            return;
        }
        remaining = quiz.questions();
        answers.clear();
        render();
    }

    private void showError(QuizzleError error) {
        String prefix = switch (error) {
            case QuizzleError.LoadProblem p -> "Cannot read this file. Check the path and permissions. ";
            case QuizzleError.ParseProblem p -> "Line " + p.line() + " — ";
            case QuizzleError.QuestionProblem p -> "Question " + p.number() + " — ";
            case QuizzleError.ResponseProblem p -> "";
        };
        view.problem(prefix + error.message());
    }

    private void submit() {
        if (remaining.isEmpty()) return;
        var result = ResponseParser.parseResponse(remaining.head(), view.answerText(), answers.size() + 1);
        if (result.isError()) {
            showError(result.getError());
            return;
        }
        answers.add(result.get());
        remaining = remaining.tail();
        render();
    }

    private void render() {
        if (remaining.isEmpty()) {
            var report = api.grade(quiz, new Submission(VList.from(answers)));
            view.showStep("Quiz complete.", "Score: " + report, false);
        } else {
            String status = "Question %d of %d".formatted(answers.size() + 1, quiz.questions().length());
            view.showStep(QuestionDisplay.format(remaining.head()), status, true);
        }
    }
}

