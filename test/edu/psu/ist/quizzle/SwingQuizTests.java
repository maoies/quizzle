package edu.psu.ist.quizzle;

import edu.psu.ist.quizzle.api.Quizzle;
import edu.psu.ist.quizzle.controller.QuizController;
import edu.psu.ist.quizzle.view.QuizView;
import java.awt.*;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

class SwingQuizTests {
    @Test void completeAttemptAndReload(@TempDir Path dir) throws Exception {
        var empty = Files.createFile(dir.resolve("empty.quizzle"));
        SwingUtilities.invokeAndWait(() -> {
            var view = new QuizView();
            new QuizController(view, new Quizzle());
            var fields = controls(view, JTextField.class);
            var path = fields.get(0);
            var answer = fields.get(1);
            var buttons = controls(view, JButton.class);
            var load = buttons.stream().filter(b -> b.getText().equals("Load")).findFirst().orElseThrow();
            var submit = buttons.stream().filter(b -> b.getText().equals("Submit Answer")).findFirst().orElseThrow();
            var prompt = controls(view, JTextArea.class).getFirst();
            assertFalse(prompt.isEditable());
            assertFalse(submit.isEnabled());
            path.setText("quiz-scripts/sample.quizzle");
            load.doClick();
            assertTrue(submit.isEnabled());
            answer.setText("extends");
            submit.doClick();
            assertTrue(prompt.getText().contains("3. Oak"));
            assertEquals("", answer.getText());
            answer.setText("99");
            submit.doClick();
            assertTrue(hasLabel(view,"Unknown choice"));
            assertTrue(hasLabel(view,"Question 2 of 4"));
            path.setText(dir.resolve("missing").toString());
            load.doClick();
            assertTrue(hasLabel(view,"Cannot read"));
            assertEquals("99", answer.getText());
            for (String input : List.of("3", "4, 2, 3", "two")) {
                answer.setText(input);
                submit.doClick();
            }
            assertTrue(hasLabel(view, "Question 4 of 4"));
            assertTrue(hasLabel(view, "Enter a finite number"));
            assertEquals("two", answer.getText());
            assertTrue(submit.isEnabled());
            answer.setText("0");
            submit.doClick();
            assertTrue(hasLabel(view,"3 / 4"));
            assertFalse(submit.isEnabled());
            path.setText("quiz-scripts/sample.quizzle");
            load.doClick();
            answer.setText("wrong");
            submit.doClick();
            assertTrue(hasLabel(view, "Question 2 of 4"));
            load.doClick();
            assertTrue(hasLabel(view, "Question 1 of 4"));
            assertFalse(prompt.getText().contains("extends"));
            for (String value : List.of("extends", "3", "2,3,4", "1.41421356")) {
                answer.setText(value);
                submit.doClick();
            }
            assertTrue(hasLabel(view, "4 / 4"));
            assertFalse(submit.isEnabled());
            path.setText(empty.toString());
            load.doClick();
            assertTrue(hasLabel(view,"0 / 0"));
            assertFalse(answer.isEnabled());
        });
    }

    private static boolean hasLabel(Container view, String fragment) {
        return controls(view, JLabel.class).stream().anyMatch(label -> label.getText().contains(fragment));
    }

    private static <T extends Component> List<T> controls(Container parent, Class<T> type) {
        var found = new ArrayList<T>();
        for (var child : parent.getComponents()) {
            if (type.isInstance(child)) found.add(type.cast(child));
            if (child instanceof Container group) found.addAll(controls(group, type));
        }
        return found;
    }
}


