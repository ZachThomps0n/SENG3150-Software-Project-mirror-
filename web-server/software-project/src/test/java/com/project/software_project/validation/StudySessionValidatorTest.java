package com.project.software_project.validation;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class StudySessionValidatorTest {

    private StudySessionValidator validator;

    @BeforeEach
    void setUp() {
        validator = new StudySessionValidator();
    }

    @Test
    void validSession_withTitleAndActivity_isAccepted() {
        // Arrange
        String title = "Algorithms Study";
        List<Integer> activityMinutes = List.of(30);

        // Act
        boolean result = validator.isValid(title, activityMinutes);

        // Assert
        assertTrue(result);
    }

    @Test
    void emptyTitle_isRejected() {
        // Arrange
        String title = "";
        List<Integer> activityMinutes = List.of(30);

        // Act
        boolean result = validator.isValid(title, activityMinutes);

        // Assert
        assertFalse(result);
    }

    @Test
    void zeroActivities_isRejected() {
        // Arrange
        String title = "Algorithms Study";
        List<Integer> activityMinutes = List.of();

        // Act
        boolean result = validator.isValid(title, activityMinutes);

        // Assert
        assertFalse(result);
    }

    @Test
    void nonPositiveMinutes_areRejected() {
        // Arrange
        String title = "Algorithms Study";

        // Act + Assert
        assertFalse(validator.isValid(title, List.of(0)));
        assertFalse(validator.isValid(title, List.of(-10)));
    }
}