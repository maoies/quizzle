package edu.psu.ist.quizzle.model;

public record GradeReport(int numberCorrect, int outOf) {
    public double percentage() {
        if (outOf == 0) {
            return 0.0;
        }
        return (double) numberCorrect / outOf;
    }

    @Override public String toString() {
        return "%d / %d".formatted(numberCorrect, outOf);
    }
}
