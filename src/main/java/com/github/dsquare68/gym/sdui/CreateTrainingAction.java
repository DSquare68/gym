package com.github.dsquare68.gym.sdui;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

import com.github.dsquare68.gym.entity.TrainingRecord;
import com.github.dsquare68.homeforgeapi.sdui.ActionResult;
import com.github.dsquare68.homeforgeapi.sdui.SduiValidationException;

/**
 * The {@code create_training} action: saves a submitted {@code gym.create_training}
 * screen as {@code TRAININGS} rows.
 *
 * <p>Same numbering as {@code PostCalls#addTraining}: the next free
 * {@code ID_TRAINING} for all rows, and a next free {@code SCHEMA} when "new
 * schema" is checked (otherwise the picked scheme, or 0). Unknown exercise names
 * are added to the catalogue as user exercises.
 *
 * <p>Idempotent on the client uuid: the uuid is stored in the same transaction
 * as the rows, so a retried submit is a no-op and a crash can't leave one
 * without the other.
 */
public class CreateTrainingAction {

    public static final String ACTION_ID = "create_training";

    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm");

    private final GymStore store;
    private final Clock clock;

    public CreateTrainingAction(GymStore store, Clock clock) {
        this.store = Objects.requireNonNull(store);
        this.clock = Objects.requireNonNull(clock);
    }

    public ActionResult run(UUID uuid, Instant occurredAt, Map<String, Object> values) {
        if (uuid == null) {
            throw new SduiValidationException(Map.of("uuid", TrainingValues.REQUIRED));
        }
        try {
            return store.inTransaction(() -> save(uuid, occurredAt, values));
        } catch (SduiValidationException e) {
            throw e;
        } catch (RuntimeException e) {
            // Two submits of the same uuid at once: the second one's insert of the
            // uuid fails once the first commits. That is a duplicate, not an error.
            if (store.isProcessed(uuid)) {
                return ActionResult.duplicate();
            }
            throw e;
        }
    }

    private ActionResult save(UUID uuid, Instant occurredAt, Map<String, Object> values) {
        if (store.isProcessed(uuid)) {
            return ActionResult.duplicate();
        }
        TrainingSubmission submission = TrainingValues.parse(values);
        if (submission.schemaId() != null && !store.schemaExists(submission.schemaId())) {
            throw new SduiValidationException(Map.of("schemaId", "Unknown scheme"));
        }

        Map<String, Long> exerciseIds = new LinkedHashMap<>();
        for (TrainingSubmission.ExerciseEntry e : submission.exercises()) {
            exerciseIds.computeIfAbsent(e.exercise(),
                    name -> store.exerciseIdByName(name).orElseGet(() -> store.addExercise(name)));
        }

        long idTraining = store.maxTrainingId() + 1;
        int schema = submission.newSchema() ? store.maxSchemaId() + 1
                : submission.schemaId() == null ? 0 : submission.schemaId();
        LocalDateTime at = LocalDateTime.ofInstant(occurredAt == null ? clock.instant() : occurredAt, clock.getZone());

        List<TrainingRecord> records = TrainingRecordMapper.toRecords(submission, exerciseIds, idTraining, schema,
                at.toLocalDate(), at.format(TIME));

        store.markProcessed(uuid, ACTION_ID, idTraining);
        store.saveRecords(records);
        return ActionResult.saved();
    }
}
