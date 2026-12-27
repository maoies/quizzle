package edu.psu.ist.quizzle.core;

import edu.psu.ist.quizzle.model.*;
import io.github.dt.VList;

public final class QuestionDisplay {
    private QuestionDisplay() {}

    static VList<Choice> choices(Question question) {
        return switch (question) {
            case Question.SingleChoice q -> q.choices();
            case Question.MultiChoice q -> q.choices();
            default -> VList.empty();
        };
    }

    public static String format(Question question) {
        var text = new StringBuilder(question.prompt());
        for (var c : choices(question)) text.append("\n").append(c.id()).append(". ").append(c.label());
        if (question instanceof Question.MultiChoice) text.append("\nEnter IDs separated by commas.");
        return text.toString();
    }
}
