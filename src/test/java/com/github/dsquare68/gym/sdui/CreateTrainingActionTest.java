package com.github.dsquare68.gym.sdui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.github.dsquare68.gym.entity.TrainingRecord;
import com.github.dsquare68.homeforgeapi.sdui.ActionResult;
import com.github.dsquare68.homeforgeapi.sdui.SduiValidationException;

class CreateTrainingActionTest {

    private static final ZoneId WARSAW = ZoneId.of("Europe/Warsaw");
    private static final Instant SUBMITTED = Instant.parse("2026-12-20T17:05:00Z"); // 18:05 in Warsaw

    private InMemoryGymStore store;
    private CreateTrainingAction action;

    @BeforeEach
    void setUp() {
        store = new InMemoryGymStore()
                .exercise("Przysiad", 1)
                .record(7, 4, 1, "Nogi") // existing scheme 4, training 7
                .record(6, 2, 0, "Old");
        action = new CreateTrainingAction(store, Clock.fixed(Instant.parse("2027-01-01T00:00:00Z"), WARSAW));
    }

    private static Map<String, Object> values(boolean newSchema, Object schemaId) {
        return Map.of("name", "Push A", "newSchema", newSchema, "schemaId", schemaId == null ? "" : schemaId,
                "exercises", List.of(
                        Map.of("exercise", "Przysiad", "series", List.of(
                                Map.of("reps", 8, "weight", 60), Map.of("reps", 6, "weight", 65))),
                        Map.of("exercise", "Nowe ćwiczenie", "series", List.of(Map.of("reps", 12, "weight", 20))),
                        Map.of("exercise", "Nowe ćwiczenie", "series", List.of(Map.of("reps", 10, "weight", 20)))));
    }

    private List<TrainingRecord> saved() {
        return store.records.subList(2, store.records.size());
    }

    @Test
    void newSchemaGetsNextTrainingAndSchemaIds() {
        ActionResult result = action.run(UUID.randomUUID(), SUBMITTED, values(true, null));

        assertFalse(result.alreadySaved());
        assertEquals(4, saved().size());
        for (TrainingRecord r : saved()) {
            assertEquals(8L, r.getID_TRAINING());
            assertEquals(5, r.getSCHEMA());
            assertEquals(1, r.getIS_SCHEMA());
            assertEquals("Push A", r.getNAME_SCHEMA());
            assertEquals(LocalDate.of(2026, 12, 20), r.getDATE_TRAINING());
        }
    }

    @Test
    void trainingOfAnExistingSchemeUsesItsIdAndTheSubmitTime() {
        action.run(UUID.randomUUID(), SUBMITTED, values(false, "4"));

        for (TrainingRecord r : saved()) {
            assertEquals(4, r.getSCHEMA());
            assertEquals(0, r.getIS_SCHEMA());
            assertEquals("18:05", r.getTIME_TRAINING());
        }
    }

    @Test
    void noSchemePickedMeansSchemaZeroAndClockTimeWhenNoOccurredAt() {
        action.run(UUID.randomUUID(), null, values(false, null));

        assertEquals(0, saved().get(0).getSCHEMA());
        assertEquals(LocalDate.of(2027, 1, 1), saved().get(0).getDATE_TRAINING());
        assertEquals("01:00", saved().get(0).getTIME_TRAINING());
    }

    @Test
    void unknownExerciseIsAddedOnceAndReused() {
        action.run(UUID.randomUUID(), SUBMITTED, values(true, null));

        assertEquals(2, store.exercises.size());
        long newId = store.exercises.get("Nowe ćwiczenie");
        assertEquals(List.of(1L, 1L, newId, newId),
                saved().stream().map(TrainingRecord::getID_EXERCISE_NAME).toList());
    }

    @Test
    void sameUuidTwiceSavesOnce() {
        UUID uuid = UUID.randomUUID();

        ActionResult first = action.run(uuid, SUBMITTED, values(true, null));
        int rowsAfterFirst = store.records.size();
        int exercisesAfterFirst = store.exercises.size();
        ActionResult second = action.run(uuid, SUBMITTED, values(true, null));

        assertFalse(first.alreadySaved());
        assertTrue(second.alreadySaved());
        assertEquals(rowsAfterFirst, store.records.size());
        assertEquals(exercisesAfterFirst, store.exercises.size());
    }

    @Test
    void differentUuidsSaveTwoTrainings() {
        action.run(UUID.randomUUID(), SUBMITTED, values(true, null));
        action.run(UUID.randomUUID(), SUBMITTED, values(true, null));

        assertEquals(List.of(8L, 9L), saved().stream().map(TrainingRecord::getID_TRAINING).distinct().toList());
    }

    @Test
    void concurrentDuplicateLosingTheKeyRaceIsADuplicateAndRollsBack() {
        UUID uuid = UUID.randomUUID();
        action.run(uuid, SUBMITTED, values(true, null));
        int rows = store.records.size();
        int exercises = store.exercises.size();

        store.hideProcessedOnce = true; // the second request did not see the first one's commit yet
        ActionResult second = action.run(uuid, SUBMITTED, values(false, "4"));

        assertTrue(second.alreadySaved());
        assertEquals(rows, store.records.size());
        assertEquals(exercises, store.exercises.size());
    }

    @Test
    void unknownSchemeIsAFieldErrorAndWritesNothing() {
        UUID uuid = UUID.randomUUID();

        SduiValidationException e = assertThrows(SduiValidationException.class,
                () -> action.run(uuid, SUBMITTED, values(false, "99")));

        assertEquals(Map.of("schemaId", "Unknown scheme"), e.fieldErrors());
        assertEquals(2, store.records.size());
        assertEquals(1, store.exercises.size());
        assertFalse(store.isProcessed(uuid), "a rejected submit can be fixed and sent again");
    }

    @Test
    void missingUuidIsAFieldError() {
        SduiValidationException e = assertThrows(SduiValidationException.class,
                () -> action.run(null, SUBMITTED, values(true, null)));

        assertEquals(Map.of("uuid", "Required"), e.fieldErrors());
    }
}
