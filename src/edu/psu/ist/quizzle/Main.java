package edu.psu.ist.quizzle;

import edu.psu.ist.quizzle.api.Quizzle;
import edu.psu.ist.quizzle.controller.QuizController;
import edu.psu.ist.quizzle.view.QuizView;
import javax.swing.*;

public final class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            var view = new QuizView();
            new QuizController(view, new Quizzle());
            var frame = new JFrame("Quizzle");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setContentPane(view);
            frame.pack();
            frame.setMinimumSize(frame.getSize());
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}
