package edu.psu.ist.quizzle;

import edu.psu.ist.quizzle.api.Quizzle;
import edu.psu.ist.quizzle.core.*;
import edu.psu.ist.quizzle.model.*;
import io.github.dt.VList;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.*;
import static org.junit.jupiter.api.Assertions.*;

class InputTests {
    @Test void emptyFile(@TempDir Path dir) throws Exception {
        var path = Files.createFile(dir.resolve("empty.quizzle"));
        assertTrue(new Quizzle().loadQuiz(path).get().questions().isEmpty());
        assertTrue(QuizParser.parse(" \n\t").get().questions().isEmpty());
    }

    @Test void truncatedQuestionCountsBlankLines() {
        var error = QuizParser.parse("\nN\nAnswer?\n").getError();
        assertEquals(4, assertInstanceOf(QuizzleError.ParseProblem.class, error).line());
    }

    @Test void validatesAllResponseKinds() {
        var text = new Question.Text("Name?", "Oak");
        var number = new Question.Numeric("Value?", 2);
        var choices = VList.of(new Choice(1,"A",false), new Choice(2,"B",true));
        var single = new Question.SingleChoice("One?", choices);
        var multi = new Question.MultiChoice("Several?", choices);
        assertEquals(new Response.Text("Elm"), ResponseParser.parseResponse(text," Elm ",1).get());
        assertEquals(new Response.Numeric(3), ResponseParser.parseResponse(number," 3 ",2).get());
        assertEquals(new Response.SingleChoice(1), ResponseParser.parseResponse(single," 1 ",3).get());
        assertEquals(new Response.MultiChoice(VList.of(2,1)), ResponseParser.parseResponse(multi," 2, 1 ",4).get());
        invalid(text," ");
        for (String s : new String[]{"abc","NaN","Infinity","1e999"}) invalid(number,s);
        invalid(single,"1,2");
        for (String s : new String[]{"0","3","1,1","2,,1","1,",",2"}) invalid(multi,s);
    }

    private static void invalid(Question q, String value) {
        var error = ResponseParser.parseResponse(q, value, 7).getError();
        assertEquals(7, assertInstanceOf(QuizzleError.ResponseProblem.class, error).number());
    }
}
