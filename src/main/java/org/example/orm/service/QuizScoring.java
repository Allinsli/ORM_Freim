package org.example.orm.service;

import java.util.Set;

public final class QuizScoring {
    private QuizScoring() {}

    public static boolean matches(Set<Long> expected,Set<Long> selected) {
        return expected.equals(selected);
    }

    public static int percentage(int correct,int total) {
        if(total<=0 || correct<0 || correct>total)
            throw new IllegalArgumentException("Invalid score");
        return (int)Math.round(100.0*correct/total);
    }
}