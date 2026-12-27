# Quizzle

Use JDK 25 and Maven. Open the folder containing pom.xml in IntelliJ and set
the project SDK to 25. Run edu.psu.ist.quizzle.Main with this folder as the
working directory. The Swing view is built in Java, with no .form files.

From a terminal in the same folder:

    mvn test
    mvn package
    java -jar target/quizzle.jar

Click Load to open quiz-scripts/sample.quizzle or type another path first.
Enter text, a number, one choice number, or multiple numbers separated by
commas. Click Submit Answer or press Enter. Correct a format error and retry.
Loading a valid file resets the attempt. A failed load preserves it.

The controller coordinates QuizView, the Quizzle API and ResponseParser.
QuestionDisplay formats prompts without exposing keys. Grader scores a
completed Submission. SwingQuizTests exercises the buttons on the Swing
event thread.
