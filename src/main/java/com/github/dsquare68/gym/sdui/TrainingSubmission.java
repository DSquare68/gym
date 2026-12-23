package com.github.dsquare68.gym.sdui;

import java.util.List;

/**
 * Validated values of a training form ({@code gym.create_training} today,
 * {@code gym.train} later): what the phone submitted, already checked and
 * typed, with empty rows dropped.
 *
 * @param name      training / scheme name ({@code NAME_SCHEMA})
 * @param newSchema save as a new reusable scheme ({@code IS_SCHEMA=1})
 * @param schemaId  existing scheme this training belongs to, or {@code null};
 *                  always {@code null} when {@code newSchema}
 * @param exercises at least one, each with at least one series
 */
public record TrainingSubmission(String name, boolean newSchema, Integer schemaId, List<ExerciseEntry> exercises) {

    public TrainingSubmission {
        exercises = List.copyOf(exercises);
    }

    /** One exercise block: the name as typed or picked, and its series in order. */
    public record ExerciseEntry(String exercise, List<Series> series) {
        public ExerciseEntry {
            series = List.copyOf(series);
        }
    }

    /** One series: repetitions and weight in kg (0 when left empty). */
    public record Series(int reps, double weight) {
    }
}
