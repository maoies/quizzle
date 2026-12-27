package edu.psu.ist.quizzle.view;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public final class QuizView extends JPanel {
    private final JTextField path = new JTextField("quiz-scripts/sample.quizzle", 30);
    private final JButton load = new JButton("Load");
    private final JTextArea prompt = new JTextArea(10, 48);
    private final JTextField answer = new JTextField();
    private final JButton submit = new JButton("Submit Answer");
    private final JLabel progress = new JLabel("Load a quiz to begin.");
    private final JLabel feedback = new JLabel(" ");

    public QuizView() {
        super(new BorderLayout(14, 14));
        prompt.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 18));
        prompt.setMargin(new Insets(16, 18, 16, 18));
        progress.setFont(progress.getFont().deriveFont(Font.BOLD, 16f));
        progress.setForeground(new Color(15, 95, 100));
        feedback.setForeground(new Color(160, 46, 20));
        submit.setBackground(new Color(16, 91, 99));
        submit.setForeground(Color.WHITE);
        prompt.setText("Choose a quiz file and click Load to start.");
        setBorder(new EmptyBorder(12, 12, 12, 12));
        var fileRow = new JPanel(new BorderLayout(8, 0));
        fileRow.add(new JLabel("Quiz file"), BorderLayout.WEST);
        fileRow.add(path);
        fileRow.add(load, BorderLayout.EAST);
        add(fileRow, BorderLayout.NORTH);
        prompt.setEditable(false);
        prompt.setLineWrap(true);
        prompt.setWrapStyleWord(true);
        add(new JScrollPane(prompt));
        var answerRow = new JPanel(new BorderLayout(8, 0));
        answerRow.add(new JLabel("Answer"), BorderLayout.WEST);
        answerRow.add(answer);
        answerRow.add(submit, BorderLayout.EAST);
        var bottom = new JPanel(new GridLayout(3, 1, 0, 4));
        bottom.add(progress);
        bottom.add(answerRow);
        bottom.add(feedback);
        add(bottom, BorderLayout.SOUTH);
        enableAnswer(false);
    }

    public void onLoad(Runnable action) {
        load.addActionListener(e -> action.run());
        path.addActionListener(e -> action.run());
    }

    public void onSubmit(Runnable action) {
        submit.addActionListener(e -> action.run());
        answer.addActionListener(e -> action.run());
    }

    public String filePath() { return path.getText(); }
    public String answerText() { return answer.getText(); }
    public void problem(String message) { feedback.setText(message); feedback.setToolTipText(message); }

    public void showStep(String question, String status, boolean active) {
        prompt.setText(question);
        prompt.setCaretPosition(0);
        progress.setText(status);
        answer.setText("");
        feedback.setText(" ");
        feedback.setToolTipText(null);
        enableAnswer(active);
        if (active) answer.requestFocusInWindow();
    }

    private void enableAnswer(boolean enabled) {
        answer.setEnabled(enabled);
        submit.setEnabled(enabled);
    }
}

