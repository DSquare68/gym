package com.github.dsquare68.gym.sdui;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.github.dsquare68.gym.sdui.TrainingSubmission.ExerciseEntry;
import com.github.dsquare68.gym.sdui.TrainingSubmission.Series;
import com.github.dsquare68.homeforgeapi.sdui.SduiValidationException;

/**
 * Turns the raw {@code values} of a submitted training form into a
 * {@link TrainingSubmission}, or fails with per-field errors.
 *
 * <p>Expected shape (binds of {@code gym.create_training}):
 *
 * <pre>{@code
 * { "name": "Push A", "newSchema": false, "schemaId": "3",
 *   "exercises": [ { "exercise": "Przysiad", "series": [ {"reps": 8, "weight": 60} ] } ] }
 * }</pre>
 *
 * <p>Lenient about JSON types, because values come from a form: numbers may
 * arrive as strings, a decimal comma is accepted for weight, booleans may be
 * {@code "true"}. Rows the user left completely empty are skipped, as
 * {@code ExerciseCreate.getTrainingRecords} did on the phone.
 *
 * <p>Pure: no database access. Whether {@code schemaId} exists is checked by
 * the caller.
 */
public final class TrainingValues {

    static final String REQUIRED = "Required";

    private TrainingValues() {
    }

    public static TrainingSubmission parse(Map<String, Object> values) {
        Map<String, Object> v = values == null ? Map.of() : values;
        Map<String, String> errors = new LinkedHashMap<>();

        String name = text(v.get("name"));
        if (name == null) {
            errors.put("name", REQUIRED);
        }

        boolean newSchema = bool(v.get("newSchema"));
        Integer schemaId = null;
        if (!newSchema) {
            schemaId = integer(v.get("schemaId"), "schemaId", errors);
        }

        List<ExerciseEntry> exercises = new ArrayList<>();
        List<?> rawExercises = v.get("exercises") instanceof List<?> list ? list : List.of();
        for (int i = 0; i < rawExercises.size(); i++) {
            String path = "exercises[" + i + "]";
            if (!(rawExercises.get(i) instanceof Map<?, ?> item)) {
                if (rawExercises.get(i) != null) {
                    errors.put(path, "Invalid");
                }
                continue;
            }
            String exercise = text(item.get("exercise"));
            int errorsBefore = errors.size();
            List<Series> series = series(item.get("series"), path, errors);
            boolean seriesErrors = errors.size() > errorsBefore;

            if (exercise == null && series.isEmpty() && !seriesErrors) {
                continue; // a row the user never touched
            }
            if (exercise == null) {
                errors.put(path + ".exercise", REQUIRED);
            }
            if (series.isEmpty() && !seriesErrors) {
                errors.put(path + ".series", "Add at least one series");
            }
            if (exercise != null && !series.isEmpty()) {
                exercises.add(new ExerciseEntry(exercise, series));
            }
        }
        if (exercises.isEmpty() && !errors.keySet().stream().anyMatch(k -> k.startsWith("exercises"))) {
            errors.put("exercises", "Add at least one exercise");
        }

        if (!errors.isEmpty()) {
            throw new SduiValidationException(errors);
        }
        return new TrainingSubmission(name, newSchema, schemaId, exercises);
    }

    private static List<Series> series(Object raw, String exercisePath, Map<String, String> errors) {
        List<Series> result = new ArrayList<>();
        if (!(raw instanceof List<?> list)) {
            return result;
        }
        for (int j = 0; j < list.size(); j++) {
            if (!(list.get(j) instanceof Map<?, ?> s)) {
                continue;
            }
            String path = exercisePath + ".series[" + j + "]";
            Object rawReps = s.get("reps");
            Object rawWeight = s.get("weight");
            if (blank(rawReps) && blank(rawWeight)) {
                continue; // empty series slot
            }
            Integer reps = integer(rawReps, path + ".reps", errors);
            if (reps == null) {
                errors.putIfAbsent(path + ".reps", REQUIRED);
            } else if (reps < 1) {
                errors.put(path + ".reps", "Must be at least 1");
            }
            Double weight = decimal(rawWeight, path + ".weight", errors);
            if (weight != null && weight < 0) {
                errors.put(path + ".weight", "Must not be negative");
            }
            if (reps != null && reps >= 1 && (weight == null || weight >= 0)) {
                result.add(new Series(reps, weight == null ? 0 : weight));
            }
        }
        return result;
    }

    // -----------------------------------------------------------------------
    // Lenient scalar reading
    // -----------------------------------------------------------------------

    private static boolean blank(Object o) {
        return o == null || (o instanceof String s && s.isBlank());
    }

    private static String text(Object o) {
        if (o == null) {
            return null;
        }
        String s = o.toString().trim();
        return s.isEmpty() ? null : s;
    }

    private static boolean bool(Object o) {
        return o instanceof Boolean b ? b : o != null && "true".equalsIgnoreCase(o.toString().trim());
    }

    /** Whole number, or {@code null} when blank; records an error and returns {@code null} when not one. */
    private static Integer integer(Object o, String path, Map<String, String> errors) {
        if (blank(o)) {
            return null;
        }
        try {
            BigDecimal d = new BigDecimal(o.toString().trim());
            return d.intValueExact();
        } catch (NumberFormatException | ArithmeticException e) {
            errors.put(path, "Must be a whole number");
            return null;
        }
    }

    /** Decimal (dot or comma), or {@code null} when blank; records an error and returns {@code null} when not one. */
    private static Double decimal(Object o, String path, Map<String, String> errors) {
        if (blank(o)) {
            return null;
        }
        if (o instanceof Number n) {
            return n.doubleValue();
        }
        try {
            return Double.valueOf(o.toString().trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            errors.put(path, "Must be a number");
            return null;
        }
    }
}
