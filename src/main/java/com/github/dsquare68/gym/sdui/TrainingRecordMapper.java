package com.github.dsquare68.gym.sdui;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import com.github.dsquare68.gym.entity.TrainingRecord;
import com.github.dsquare68.gym.sdui.TrainingSubmission.ExerciseEntry;
import com.github.dsquare68.gym.sdui.TrainingSubmission.Series;

/**
 * {@link TrainingSubmission} -> {@code TRAININGS} rows, the way
 * {@code PostCalls#addTraining} and the phone's {@code ExerciseCreate} lay them
 * out: one row per series, all rows sharing one {@code ID_TRAINING} and
 * {@code SCHEMA}, {@code SERIE} counting from 1 within each exercise.
 *
 * <p>Pure: numbering and exercise ids are resolved by the caller.
 */
public final class TrainingRecordMapper {

    private TrainingRecordMapper() {
    }

    /**
     * @param exerciseIds catalogue id for every exercise name in {@code submission}
     * @param idTraining  {@code ID_TRAINING} shared by all rows
     * @param schema      {@code SCHEMA}: a new id for a new scheme, the picked one, or 0
     * @param date        {@code DATE_TRAINING}
     * @param time        {@code TIME_TRAINING} ({@code HH:mm}); ignored for a new scheme,
     *                    which is a template and has no time, like the seeded ones
     */
    public static List<TrainingRecord> toRecords(TrainingSubmission submission, Map<String, Long> exerciseIds,
            long idTraining, int schema, LocalDate date, String time) {
        int isSchema = submission.newSchema() ? 1 : 0;
        String timeTraining = submission.newSchema() ? null : time;
        List<TrainingRecord> records = new ArrayList<>();
        for (ExerciseEntry exercise : submission.exercises()) {
            Long exerciseId = exerciseIds.get(exercise.exercise());
            if (exerciseId == null) {
                throw new IllegalArgumentException("No id resolved for exercise '" + exercise.exercise() + "'");
            }
            int serie = 1;
            for (Series series : exercise.series()) {
                TrainingRecord r = new TrainingRecord(idTraining, exerciseId, serie++, series.reps(), series.weight(),
                        schema, isSchema, date, submission.name());
                r.setTIME_TRAINING(timeTraining);
                records.add(r);
            }
        }
        return records;
    }
}
