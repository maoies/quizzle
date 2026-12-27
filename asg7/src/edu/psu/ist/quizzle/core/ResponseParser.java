package edu.psu.ist.quizzle.core;

import edu.psu.ist.quizzle.model.*;
import io.github.dt.Result;
import io.github.dt.VList;
import java.util.LinkedHashSet;

public final class ResponseParser {
    private ResponseParser() {}

    public static Result<Response, QuizzleError> parseResponse(Question question, String rawResponse, int questionNumber) {
        String answer = rawResponse == null ? "" : rawResponse.strip();
        if (answer.isEmpty()) return error(questionNumber, "Enter an answer.");
        if (question instanceof Question.Text) return Result.ok(new Response.Text(answer));
        if (question instanceof Question.Numeric) {
            try {
                double value = Double.parseDouble(answer);
                if (Double.isFinite(value)) return Result.ok(new Response.Numeric(value));
            } catch (NumberFormatException ignored) {
                // Malformed numbers and nonfinite values share the same feedback.
            }
            return error(questionNumber, "Enter a finite number.");
        }
        var ids = new LinkedHashSet<Integer>();
        for (String token : answer.split(",", -1)) {
            String digits = token.strip();
            if (!digits.matches("[0-9]+")) return error(questionNumber, "Enter displayed choice IDs.");
            int id;
            try {
                id = Integer.parseInt(digits);
            } catch (NumberFormatException e) {
                return error(questionNumber, "Choice ID is too large.");
            }
            if (!QuestionDisplay.choices(question).exists(c -> c.id() == id))
                return error(questionNumber, "Unknown choice: " + id);
            if (!ids.add(id)) return error(questionNumber, "Repeated choice: " + id);
        }
        if (question instanceof Question.SingleChoice) {
            if (ids.size() != 1) return error(questionNumber, "Enter exactly one ID.");
            return Result.ok(new Response.SingleChoice(ids.getFirst()));
        }
        return Result.ok(new Response.MultiChoice(VList.from(ids)));
    }

    private static Result<Response, QuizzleError> error(int number, String message) {
        return Result.err(new QuizzleError.ResponseProblem(number, message));
    }
}
