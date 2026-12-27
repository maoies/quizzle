package edu.psu.ist.quizzle.api;

import edu.psu.ist.quizzle.core.Grader;
import edu.psu.ist.quizzle.core.QuizParser;
import edu.psu.ist.quizzle.model.GradeReport;
import edu.psu.ist.quizzle.model.Quiz;
import edu.psu.ist.quizzle.model.QuizzleError;
import edu.psu.ist.quizzle.model.Submission;
import io.github.dt.Result;
import io.github.dt.VList;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Scanner;

public final class Quizzle {

    public GradeReport grade(Quiz quiz, Submission submission) {
        return Grader.grade(quiz, submission);
    }

    /// Reads a quiz file, then parses its contents;
    /// file access issues and parsing problems are returned as errors
    public Result<Quiz, QuizzleError> loadQuiz(Path path) {
        try {
            var fileString = Files.readString(path);
            return parse(fileString);
        } catch (IOException e) {
            return Result.err(new QuizzleError.LoadProblem(path, e.getMessage()));
        }
    }

    /// Parses quiz text already in memory
    public Result<Quiz, QuizzleError> parse(String text) {
        return QuizParser.parse(text);
    }
}
