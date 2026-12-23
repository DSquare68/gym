package com.github.dsquare68.gym.sdui;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Supplier;

import com.github.dsquare68.gym.entity.TrainingRecord;
import com.github.dsquare68.homeforgeapi.sdui.SduiOption;

/** {@link GymStore} in memory; a failed transaction restores the state it started from. */
class InMemoryGymStore implements GymStore {

    final Map<String, Long> exercises = new LinkedHashMap<>();
    final List<TrainingRecord> records = new ArrayList<>();
    final Map<UUID, String> processed = new LinkedHashMap<>();
    private long nextExerciseId = 100;

    /** Makes the next {@link #isProcessed} answer false, as a racing submit would see it. */
    boolean hideProcessedOnce;

    InMemoryGymStore exercise(String name, long id) {
        exercises.put(name, id);
        return this;
    }

    InMemoryGymStore record(long idTraining, int schema, int isSchema, String name) {
        records.add(new TrainingRecord(idTraining, 1L, 1, 10, 50, schema, isSchema, null, name));
        return this;
    }

    @Override
    public <T> T inTransaction(Supplier<T> work) {
        Map<String, Long> exercisesBefore = new LinkedHashMap<>(exercises);
        List<TrainingRecord> recordsBefore = new ArrayList<>(records);
        Map<UUID, String> processedBefore = new LinkedHashMap<>(processed);
        try {
            return work.get();
        } catch (RuntimeException e) {
            exercises.clear();
            exercises.putAll(exercisesBefore);
            records.clear();
            records.addAll(recordsBefore);
            processed.clear();
            processed.putAll(processedBefore);
            throw e;
        }
    }

    @Override
    public boolean isProcessed(UUID uuid) {
        if (hideProcessedOnce) {
            hideProcessedOnce = false;
            return false;
        }
        return processed.containsKey(uuid);
    }

    @Override
    public void markProcessed(UUID uuid, String actionId, long idTraining) {
        if (processed.putIfAbsent(uuid, actionId) != null) {
            throw new IllegalStateException("duplicate key " + uuid);
        }
    }

    @Override
    public Optional<Long> exerciseIdByName(String name) {
        return Optional.ofNullable(exercises.get(name));
    }

    @Override
    public long addExercise(String name) {
        long id = nextExerciseId++;
        exercises.put(name, id);
        return id;
    }

    @Override
    public long maxTrainingId() {
        return records.stream().mapToLong(TrainingRecord::getID_TRAINING).max().orElse(0);
    }

    @Override
    public int maxSchemaId() {
        return records.stream().mapToInt(TrainingRecord::getSCHEMA).max().orElse(0);
    }

    @Override
    public boolean schemaExists(int schemaId) {
        return records.stream().anyMatch(r -> r.getIS_SCHEMA() == 1 && r.getSCHEMA() == schemaId);
    }

    @Override
    public void saveRecords(List<TrainingRecord> toSave) {
        records.addAll(toSave);
    }

    @Override
    public List<SduiOption> exerciseOptions(String query, int limit) {
        return exercises.keySet().stream()
                .filter(n -> n.toLowerCase().contains(query.toLowerCase()))
                .limit(limit).map(n -> new SduiOption(n, n)).toList();
    }

    @Override
    public List<SduiOption> schemaOptions() {
        return records.stream().filter(r -> r.getIS_SCHEMA() == 1)
                .map(r -> new SduiOption(String.valueOf(r.getSCHEMA()), r.getNAME_SCHEMA())).distinct().toList();
    }
}
