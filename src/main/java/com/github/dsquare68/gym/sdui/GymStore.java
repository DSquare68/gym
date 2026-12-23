package com.github.dsquare68.gym.sdui;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Supplier;

import com.github.dsquare68.gym.entity.TrainingRecord;
import com.github.dsquare68.homeforgeapi.sdui.SduiOption;

/**
 * What the SDUI actions and options need from the database. {@link JpaGymStore}
 * is the real one; tests use an in-memory one, so the save logic is testable
 * without PostgreSQL.
 */
public interface GymStore {

    /** Runs {@code work} in one transaction: everything it wrote is kept, or none of it. */
    <T> T inTransaction(Supplier<T> work);

    /** Whether a submit with this uuid was already saved. */
    boolean isProcessed(UUID uuid);

    /**
     * Records the uuid as saved. Fails if it is already recorded (primary key),
     * which is what makes two concurrent submits of the same uuid save once.
     */
    void markProcessed(UUID uuid, String actionId, long idTraining);

    Optional<Long> exerciseIdByName(String name);

    /** Adds a user exercise to the catalogue and returns its id. */
    long addExercise(String name);

    /** Highest {@code ID_TRAINING} so far, 0 when there are no trainings. */
    long maxTrainingId();

    /** Highest {@code SCHEMA} so far, 0 when there is none. */
    int maxSchemaId();

    /** Whether a template ({@code IS_SCHEMA=1}) with this {@code SCHEMA} id exists. */
    boolean schemaExists(int schemaId);

    void saveRecords(List<TrainingRecord> records);

    /** Exercise names containing {@code query} (case ignored; blank = all), value = label = name. */
    List<SduiOption> exerciseOptions(String query, int limit);

    /** Templates: value = {@code SCHEMA} id, label = {@code NAME_SCHEMA}. */
    List<SduiOption> schemaOptions();
}
