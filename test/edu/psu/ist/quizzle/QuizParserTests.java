package edu.psu.ist.quizzle;

import edu.psu.ist.quizzle.api.Quizzle;
import edu.psu.ist.quizzle.model.*;
import io.github.dt.VList;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class QuizParserTests {
    private final Quizzle api = new Quizzle();

    @Test void parsesSampleInOrderWithAnswerKeys() {
        var quiz = api.loadQuiz(Path.of("quiz-scripts", "sample.quizzle")).get();
        assertEquals(VList.<Question>of(
            new Question.Text("Which Java reserved word is used to declare a subclass?", "extends"),
            new Question.SingleChoice("What is the original name of the Java language?", VList.of(
                new Choice(1,"*7",false), new Choice(2,"C--",false), new Choice(3,"Oak",true),
                new Choice(4,"Gosling",false))),
            new Question.MultiChoice("Which of the following types are supertypes of Rectangle?", VList.of(
                new Choice(1,"PrintStream",false), new Choice(2,"Shape",true),
                new Choice(3,"RectangularShape",true), new Choice(4,"Object",true), new Choice(5,"String",false))),
            new Question.Numeric("What is the square root of 2?", 1.41421356)), quiz.questions());
    }

    @Test void malformedNumericReportsPhysicalLine() {
        var err = api.parse("\nN\nNumber?\nabc").getError();
        assertEquals(4, assertInstanceOf(QuizzleError.ParseProblem.class, err).line());
    }

    @Test void singleChoiceRejectsTwoCorrectChoices() {
        var err = api.parse("T\nFirst?\nYes\nS\nPick one\n+ A\n+ B").getError();
        assertEquals(2, assertInstanceOf(QuizzleError.QuestionProblem.class, err).number());
    }
}
