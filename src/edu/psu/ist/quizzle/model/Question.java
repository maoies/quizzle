package edu.psu.ist.quizzle.model;

import io.github.dt.VList;

public sealed interface Question {

    String prompt();

    record Text(String prompt, String answer)                 implements Question {}
    record Numeric(String prompt, double answer)              implements Question {}
    record SingleChoice(String prompt, VList<Choice> choices) implements Question {}
    record MultiChoice(String prompt, VList<Choice> choices)  implements Question {}
}
