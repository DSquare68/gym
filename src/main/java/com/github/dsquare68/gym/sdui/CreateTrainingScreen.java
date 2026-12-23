package com.github.dsquare68.gym.sdui;

import static com.github.dsquare68.gym.sdui.SduiNodes.list;
import static com.github.dsquare68.gym.sdui.SduiNodes.node;
import static com.github.dsquare68.gym.sdui.SduiNodes.obj;

import java.util.Map;

/**
 * {@code gym.create_training}: the SDUI version of the beta
 * {@code activity_create_training} + {@code add_training_component_basic} +
 * {@code serie_add_training}. See {@code docs/SDUI_GYM_SCREENS.md} 4.2.
 */
public final class CreateTrainingScreen {

    public static final String SCREEN_ID = "create_training";

    /** Empty exercise blocks shown at first (beta had 6 static ones). */
    static final int INITIAL_EXERCISES = 3;
    /** Empty series per exercise (beta's "simple" mode saved 3 identical ones). */
    static final int INITIAL_SERIES = 3;

    private CreateTrainingScreen() {
    }

    public static Map<String, Object> build() {
        return node("screen",
                "id", "gym." + SCREEN_ID,
                "title", "Nowy trening",
                "toolbar", list(
                        node("button", "id", "save", "label", "Zapisz", "icon", "add",
                                "action", obj("submit", CreateTrainingAction.ACTION_ID))),
                "children", list(
                        node("scroll", "direction", "vertical", "children", list(exercises())),
                        node("row", "children", list(
                                node("checkbox", "id", "newSchema", "bind", "newSchema",
                                        "label", "Nowy schemat", "default", false),
                                node("select", "id", "schemaId", "bind", "schemaId", "hint", "Schemat",
                                        "optionsSource", GymSduiProvider.OPTIONS_SCHEMAS,
                                        "visibleWhen", obj("bind", "newSchema", "equals", false)))),
                        node("text_input", "id", "name", "bind", "name", "hint", "Nazwa treningu",
                                "required", true)));
    }

    /** The exercise block shared with {@code gym.train} (later): name + series of reps/weight. */
    static Map<String, Object> exercises() {
        return node("repeat",
                "id", "exercises", "bind", "exercises", "orientation", "vertical",
                "min", 1, "addLabel", "Dodaj ćwiczenie",
                "default", emptyItems(INITIAL_EXERCISES),
                "item", node("column", "children", list(
                        node("autocomplete", "id", "exercise", "bind", "exercise", "hint", "Ćwiczenie",
                                "optionsSource", GymSduiProvider.OPTIONS_EXERCISES, "allowNew", true,
                                "minChars", 2, "required", true),
                        node("scroll", "direction", "horizontal", "children", list(series())))));
    }

    private static Map<String, Object> series() {
        return node("repeat",
                "id", "series", "bind", "series", "orientation", "horizontal",
                "min", 1, "addLabel", "+", "showIndex", true,
                "default", emptyItems(INITIAL_SERIES),
                "item", node("column", "children", list(
                        node("number_input", "id", "reps", "bind", "reps", "hint", "Powtórzenia",
                                "integer", true, "min", 1, "required", true),
                        node("number_input", "id", "weight", "bind", "weight", "hint", "Ciężar (kg)",
                                "min", 0))));
    }

    private static Object emptyItems(int n) {
        Object[] items = new Object[n];
        for (int i = 0; i < n; i++) {
            items[i] = Map.of();
        }
        return list(items);
    }
}
