package edu.psu.ist.quizzle;

import edu.psu.ist.quizzle.api.Quizzle;
import edu.psu.ist.quizzle.core.Grader;
import edu.psu.ist.quizzle.model.Choice;
import edu.psu.ist.quizzle.model.GradeReport;
import edu.psu.ist.quizzle.model.Question;
import edu.psu.ist.quizzle.model.Quiz;
import edu.psu.ist.quizzle.model.Response;
import edu.psu.ist.quizzle.model.Submission;
import io.github.dt.VList;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class QuestionTests {
    @Test
    void textIgnoresSurroundingWhitespaceAndCase() {
        var question = new Question.Text("Java subclass keyword?", " extends ");

        Assertions.assertTrue(Grader.grade(question, new Response.Text("\tEXTENDS\n")));
        Assertions.assertFalse(Grader.grade(question, new Response.Text("implements")));
    }

    @Test
    void numericUsesASmallTolerance() {
        var question = new Question.Numeric("Square root of 2?", 1.41421356);

        Assertions.assertTrue(Grader.grade(question, new Response.Numeric(1.41421356)));
        Assertions.assertTrue(Grader.grade(question, new Response.Numeric(1.414214)));
        Assertions.assertTrue(Grader.grade(question, new Response.Numeric(1.414213)));
        Assertions.assertFalse(Grader.grade(question, new Response.Numeric(1.41422)));
        Assertions.assertFalse(Grader.grade(question, new Response.Numeric(1.41420)));
    }

    @Test
    void singleChoiceUsesTheCorrectChoiceId() {
        var question = new Question.SingleChoice("Original name of Java?", VList.of(
                new Choice(1, "*7", false),
                new Choice(2, "Oak", true)
        ));

        Assertions.assertTrue(Grader.grade(question, new Response.SingleChoice(2)));
        Assertions.assertFalse(Grader.grade(question, new Response.SingleChoice(1)));
        Assertions.assertFalse(Grader.grade(question, new Response.SingleChoice(99)));
    }

    @Test
    void multiChoiceNeedsAllAndOnlyCorrectChoices() {
        var question = new Question.MultiChoice("Supertypes of Rectangle?", VList.of(
                new Choice(1, "Shape", true),
                new Choice(2, "String", false),
                new Choice(3, "Object", true)
        ));

        Assertions.assertTrue(Grader.grade(question, new Response.MultiChoice(VList.of(3, 1))));
        Assertions.assertFalse(Grader.grade(question, new Response.MultiChoice(VList.of(1))));
        Assertions.assertFalse(Grader.grade(question, new Response.MultiChoice(VList.of(1, 2, 3))));
        Assertions.assertFalse(Grader.grade(question, new Response.MultiChoice(VList.of(1, 3, 99))));
        Assertions.assertFalse(Grader.grade(question, new Response.MultiChoice(VList.empty())));
    }

    @Test
    void apiGradesAMixedQuizWithoutChangingInputs() {
        var questions = VList.<Question>of(
                new Question.Text("Subclass keyword?", "extends"),
                new Question.Numeric("Two plus two?", 4.0),
                new Question.SingleChoice("Pick A", VList.of(new Choice(1, "A", true))),
                new Question.MultiChoice("Pick B", VList.of(new Choice(2, "B", true)))
        );
        var responses = VList.<Response>of(
                new Response.Text("EXTENDS"),
                new Response.Numeric(5.0),
                new Response.SingleChoice(1),
                new Response.MultiChoice(VList.of(2))
        );
        var quiz = new Quiz(questions);
        var submission = new Submission(responses);

        var report = new Quizzle().grade(quiz, submission);

        Assertions.assertEquals(new GradeReport(3, 4), report);
        Assertions.assertEquals(0.75, report.percentage());
        Assertions.assertEquals("3 / 4", report.toString());
        Assertions.assertEquals(questions, quiz.questions());
        Assertions.assertEquals(responses, submission.responses());
    }

    @Test
    void emptyQuizScoresZero() {
        var report = new Quizzle().grade(new Quiz(VList.empty()), new Submission(VList.empty()));

        Assertions.assertEquals(new GradeReport(0, 0), report);
        Assertions.assertEquals(0.0, report.percentage());
    }
}
