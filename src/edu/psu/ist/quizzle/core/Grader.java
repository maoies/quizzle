package edu.psu.ist.quizzle.core;

import edu.psu.ist.quizzle.model.GradeReport;
import edu.psu.ist.quizzle.model.Question;
import edu.psu.ist.quizzle.model.Quiz;
import edu.psu.ist.quizzle.model.Response;
import edu.psu.ist.quizzle.model.Submission;
import io.github.dt.Pair;
import io.github.dt.VHashSet;

public final class Grader {
    private static final double NumericToleranceDelta = 0.000001;

    private Grader() {}

    public static boolean grade(Question question, Response response) {
        // todo: get rid of the .strip() -- the parser will handle that normalization...
        return switch (Pair.of(question, response)) {

            case Pair(Question.Text(_, var ans), Response.Text(var stuAns)) ->
                    ans.strip().equalsIgnoreCase(stuAns.strip());

            case Pair(Question.Numeric q, Response.Numeric r) ->
                    Math.abs(q.answer() - r.provided()) <= NumericToleranceDelta;

            case Pair(Question.SingleChoice q, Response.SingleChoice r) ->
                    q.choices().exists(c -> c.id() == r.choiceId() && c.isCorrect());

            case Pair(Question.MultiChoice q,  Response.MultiChoice r) ->
                    gradeMultiChoice(q, r);
            default -> false;
        };
    }

    private static boolean gradeMultiChoice(Question.MultiChoice question, Response.MultiChoice response) {
        var correctIds = VHashSet.from(question.choices()
                .filter(c -> c.isCorrect())
                .map(c -> c.id()));
        var selectedIds = VHashSet.from(response.selections());

        // Set equality requires all and only the correct IDs, regardless of order.
        return correctIds.equals(selectedIds);
    }

    public static GradeReport grade(Quiz quiz, Submission submission) {
        var questions = quiz.questions();
        var responses = submission.responses();
        int correct = 0;

        while (!questions.isEmpty()) {
            if (grade(questions.head(), responses.head())) {
                correct++;
            }
            questions = questions.tail();
            responses = responses.tail();
        }
        return new GradeReport(correct, quiz.questions().length());
    }
}
