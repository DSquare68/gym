package com.github.dsquare68.gym.sdui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

import com.github.dsquare68.gym.sdui.TrainingSubmission.ExerciseEntry;
import com.github.dsquare68.gym.sdui.TrainingSubmission.Series;
import com.github.dsquare68.homeforgeapi.sdui.SduiValidationException;

class TrainingValuesTest {

    @Test
    void parsesFormValuesLeniently() {
        TrainingSubmission s = TrainingValues.parse(Map.of(
                "name", "  Push A ",
                "newSchema", "false",
                "schemaId", "3",
                "exercises", List.of(
                        Map.of("exercise", "Przysiad", "series", List.of(
                                Map.of("reps", 8, "weight", 60),
                                Map.of("reps", "6", "weight", "62,5"))),
                        Map.of("exercise", "Plank", "series", List.of(Map.of("reps", 1))))));

        assertEquals("Push A", s.name());
        assertFalse(s.newSchema());
        assertEquals(3, s.schemaId());
        assertEquals(List.of(
                new ExerciseEntry("Przysiad", List.of(new Series(8, 60), new Series(6, 62.5))),
                new ExerciseEntry("Plank", List.of(new Series(1, 0)))), s.exercises());
    }

    @Test
    void skipsUntouchedRowsAndEmptySeriesSlots() {
        TrainingSubmission s = TrainingValues.parse(Map.of(
                "name", "A",
                "exercises", List.of(
                        Map.of(),
                        Map.of("exercise", "Przysiad", "series", List.of(
                                Map.of(), Map.of("reps", 5, "weight", 100), Map.of("reps", "", "weight", ""))),
                        Map.of("exercise", "", "series", List.of(Map.of(), Map.of())))));

        assertEquals(List.of(new ExerciseEntry("Przysiad", List.of(new Series(5, 100)))), s.exercises());
    }

    @Test
    void newSchemaIgnoresSchemaId() {
        TrainingSubmission s = TrainingValues.parse(Map.of("name", "A", "newSchema", true, "schemaId", "9",
                "exercises", List.of(Map.of("exercise", "X", "series", List.of(Map.of("reps", 1))))));

        assertTrue(s.newSchema());
        assertNull(s.schemaId());
    }

    @Test
    void reportsMissingNameAndNoExercises() {
        SduiValidationException e = assertThrows(SduiValidationException.class,
                () -> TrainingValues.parse(Map.of("exercises", List.of(Map.of()))));

        assertEquals(Map.of("name", "Required", "exercises", "Add at least one exercise"), e.fieldErrors());
    }

    @Test
    void reportsFieldErrorsWithIndexedPaths() {
        Map<String, Object> values = new HashMap<>();
        values.put("name", "A");
        values.put("schemaId", "x");
        values.put("exercises", List.of(
                Map.of("exercise", "Przysiad", "series", List.of(
                        Map.of("reps", "abc", "weight", 10),
                        Map.of("reps", 0),
                        Map.of("weight", 20),
                        Map.of("reps", 5, "weight", -1))),
                Map.of("series", List.of(Map.of("reps", 5))),
                Map.of("exercise", "Wiosłowanie", "series", List.of())));

        SduiValidationException e = assertThrows(SduiValidationException.class, () -> TrainingValues.parse(values));

        assertEquals(Map.of(
                "schemaId", "Must be a whole number",
                "exercises[0].series[0].reps", "Must be a whole number",
                "exercises[0].series[1].reps", "Must be at least 1",
                "exercises[0].series[2].reps", "Required",
                "exercises[0].series[3].weight", "Must not be negative",
                "exercises[1].exercise", "Required",
                "exercises[2].series", "Add at least one series"), e.fieldErrors());
    }
}
