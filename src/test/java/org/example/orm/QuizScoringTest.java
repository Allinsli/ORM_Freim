package org.example.orm;

import java.util.Set;
import org.example.orm.service.QuizScoring;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class QuizScoringTest {
    @Test
    void allAnswersCorrect() {
        assertTrue(QuizScoring.matches(Set.of(1L,2L),Set.of(2L,1L)));
    }

    @Test
    void incompleteAnswerIsIncorrect() {
        assertFalse(QuizScoring.matches(Set.of(1L,2L),Set.of(1L)));
    }

    @Test
    void extraAnswerIsIncorrect() {
        assertFalse(QuizScoring.matches(Set.of(1L),Set.of(1L,2L)));
    }

    @Test
    void scoreIsPercentage() {
        assertEquals(75,QuizScoring.percentage(3,4));
    }

    @Test
    void invalidScoreRejected() {
        assertThrows(IllegalArgumentException.class,() -> QuizScoring.percentage(0,0));
    }
}