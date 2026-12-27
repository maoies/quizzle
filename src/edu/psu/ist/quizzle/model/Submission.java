package edu.psu.ist.quizzle.model;

import io.github.dt.VList;

public record Submission(VList<Response> responses) {
}
