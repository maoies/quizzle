package edu.psu.ist.quizzle.core;

import edu.psu.ist.quizzle.model.*;
import io.github.dt.Result;
import io.github.dt.VList;
import java.util.ArrayList;
import java.util.regex.Pattern;

public final class QuizParser {
    private static final Pattern TYPE = Pattern.compile("[TNSM]");
    private QuizParser() {}

    public static Result<Quiz, QuizzleError> parse(String text) {
        var lines = text.lines().toList();
        var questions = new ArrayList<Question>();
        int i = 0;
        while (i < lines.size()) {
            String type = lines.get(i++).strip();
            if (type.isEmpty()) continue;
            if (!TYPE.matcher(type).matches()) return malformed(i, "Expected T, N, S or M.");
            int number = questions.size() + 1;
            if (i == lines.size()) return malformed(i + 1, "Missing question prompt.");
            String prompt = lines.get(i++).strip();
            if (prompt.isEmpty()) return invalid(number, "The prompt is blank.");
            if (type.equals("T") || type.equals("N")) {
                if (i == lines.size()) return malformed(i + 1, "Missing answer line.");
                String answer = lines.get(i++).strip();
                if (type.equals("T")) {
                    if (answer.isEmpty()) return invalid(number, "The text answer is blank.");
                    questions.add(new Question.Text(prompt, answer));
                } else {
                    double value;
                    try {
                        value = Double.parseDouble(answer);
                    } catch (NumberFormatException e) {
                        return malformed(i, "Expected a numeric answer.");
                    }
                    if (!Double.isFinite(value)) return invalid(number, "The answer must be finite.");
                    questions.add(new Question.Numeric(prompt, value));
                }
                continue;
            }
            var choices = new ArrayList<Choice>();
            int correct = 0;
            while (i < lines.size()) {
                String line = lines.get(i).stripLeading();
                if (line.isBlank() || TYPE.matcher(line.strip()).matches()) break;
                i++;
                char mark = line.charAt(0);
                if ((mark != '+' && mark != '-') || line.length() < 2
                        || !Character.isWhitespace(line.charAt(1))) {
                    return malformed(i, "Expected + or - followed by whitespace and a label.");
                }
                String label = line.substring(1).strip();
                if (label.isEmpty()) return invalid(number, "A choice label is blank.");
                boolean key = mark == '+';
                if (key) correct++;
                if (type.equals("S") && correct > 1) return invalid(number, "Multiple correct single choices.");
                choices.add(new Choice(choices.size() + 1, label, key));
            }
            if (correct == 0) return invalid(number, "At least one choice must be correct.");
            var items = VList.from(choices);
            questions.add(type.equals("S") ? new Question.SingleChoice(prompt, items)
                    : new Question.MultiChoice(prompt, items));
        }
        return Result.ok(new Quiz(VList.from(questions)));
    }

    private static Result<Quiz, QuizzleError> malformed(int line, String message) {
        return Result.err(new QuizzleError.ParseProblem(line, message));
    }

    private static Result<Quiz, QuizzleError> invalid(int number, String message) {
        return Result.err(new QuizzleError.QuestionProblem(number, message));
    }
}
