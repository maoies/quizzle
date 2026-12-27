package edu.psu.ist.quizzle.model;

import java.nio.file.Path;

/// Describes an error; the caller formats and displays it.
/// Line and question numbers start at 1.
public sealed interface QuizzleError {

    String message();

    record LoadProblem(Path path, String message)      implements QuizzleError {}
    record ParseProblem(int line, String message)      implements QuizzleError {}
    record QuestionProblem(int number, String message) implements QuizzleError {}
    record ResponseProblem(int number, String message) implements QuizzleError {}
}
