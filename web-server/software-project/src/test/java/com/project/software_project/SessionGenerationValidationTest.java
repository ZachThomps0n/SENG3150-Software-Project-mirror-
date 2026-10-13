package com.project.software_project;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SessionGenerationValidationTest {

    private static boolean isValidGenerationRequest(Long duration, String energyLevel, String goal) {
        return duration != null
                && duration > 0L
                && energyLevel != null
                && !energyLevel.isBlank()
                && goal != null
                && !goal.isBlank();
    }

    // Unit test (pure function, no DB/AI calls): valid duration, energy,
    // and goal are accepted.
    @Test
    void isValidGenerationRequest_withValidInput_returnsTrue() {
        assertTrue(isValidGenerationRequest(60L, "High", "Pass the exam"));
    }

    // Unit test (pure function, no DB/AI calls): a non-positive duration
    // is rejected.
    @Test
    void isValidGenerationRequest_withZeroDuration_returnsFalse() {
        assertFalse(isValidGenerationRequest(0L, "High", "Pass the exam"));
    }

    @Test
    void isValidGenerationRequest_withNegativeDuration_returnsFalse() {
        assertFalse(isValidGenerationRequest(-10L, "High", "Pass the exam"));
    }

    // Unit test (pure function, no DB/AI calls): a blank or null energy
    // level is rejected.
    @Test
    void isValidGenerationRequest_withBlankEnergy_returnsFalse() {
        assertFalse(isValidGenerationRequest(60L, "", "Pass the exam"));
    }

    @Test
    void isValidGenerationRequest_withNullEnergy_returnsFalse() {
        assertFalse(isValidGenerationRequest(60L, null, "Pass the exam"));
    }

    // Unit test (pure function, no DB/AI calls): a blank or null goal is
    // rejected.
    @Test
    void isValidGenerationRequest_withBlankGoal_returnsFalse() {
        assertFalse(isValidGenerationRequest(60L, "High", ""));
    }

    @Test
    void isValidGenerationRequest_withNullGoal_returnsFalse() {
        assertFalse(isValidGenerationRequest(60L, "High", null));
    }
}
