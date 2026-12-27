package edu.psu.ist.quizzle.model;

import io.github.dt.VList;

public sealed interface Response {
    record Text(String provided)                  implements Response {}
    record Numeric(double provided)               implements Response {}
    record MultiChoice(VList<Integer> selections) implements Response {}
    record SingleChoice(int choiceId)             implements Response {}
}
