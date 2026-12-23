package com.github.dsquare68.gym.sdui;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Supplier;

import org.springframework.transaction.support.TransactionTemplate;

import com.github.dsquare68.gym.entity.ExerciseName;
import com.github.dsquare68.gym.entity.SduiSubmission;
import com.github.dsquare68.gym.entity.TrainingRecord;
import com.github.dsquare68.gym.persistence.GymPersistence;
import com.github.dsquare68.homeforgeapi.sdui.SduiOption;

/** {@link GymStore} over the plugin's own JPA context. */
public class JpaGymStore implements GymStore {

    private final GymPersistence persistence;
    private final TransactionTemplate tx;

    public JpaGymStore(GymPersistence persistence) {
        this.persistence = persistence;
        this.tx = new TransactionTemplate(persistence.transactionManager());
    }

    @Override
    public <T> T inTransaction(Supplier<T> work) {
        return tx.execute(status -> work.get());
    }

    @Override
    public boolean isProcessed(UUID uuid) {
        return persistence.sduiSubmissions().existsById(uuid);
    }

    @Override
    public void markProcessed(UUID uuid, String actionId, long idTraining) {
        // Flush now so a concurrent submit of the same uuid hits the key here,
        // before any training rows are written.
        persistence.sduiSubmissions().saveAndFlush(new SduiSubmission(uuid, actionId, Instant.now(), idTraining));
    }

    @Override
    public Optional<Long> exerciseIdByName(String name) {
        return persistence.exerciseNames().findByName(name).map(ExerciseName::getId);
    }

    @Override
    public long addExercise(String name) {
        return persistence.exerciseNames().saveAndFlush(ExerciseName.added(name, null)).getId();
    }

    @Override
    public long maxTrainingId() {
        return persistence.trainings().maxTrainingId();
    }

    @Override
    public int maxSchemaId() {
        return persistence.trainings().maxSchemaId();
    }

    @Override
    public boolean schemaExists(int schemaId) {
        return persistence.trainings().countSchemaRows(schemaId) > 0;
    }

    @Override
    public void saveRecords(List<TrainingRecord> records) {
        persistence.trainings().saveAll(records);
    }

    @Override
    public List<SduiOption> exerciseOptions(String query, int limit) {
        return persistence.exerciseNames().findTop50ByNameContainingIgnoreCaseOrderByNameAsc(query).stream()
                .limit(limit)
                .map(e -> new SduiOption(e.getName(), e.getName()))
                .toList();
    }

    @Override
    public List<SduiOption> schemaOptions() {
        return persistence.trainings().schemaIdsAndNames().stream()
                .map(row -> new SduiOption(String.valueOf(((Number) row[0]).intValue()), (String) row[1]))
                .toList();
    }
}
