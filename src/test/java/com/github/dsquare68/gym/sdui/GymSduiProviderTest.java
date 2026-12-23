package com.github.dsquare68.gym.sdui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Clock;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.github.dsquare68.homeforgeapi.sdui.SduiOption;

class GymSduiProviderTest {

    private final InMemoryGymStore store = new InMemoryGymStore()
            .exercise("Przysiad", 1).exercise("Przysiad bułgarski", 2).exercise("Plank", 3)
            .record(1, 4, 1, "Nogi");
    private final GymSduiProvider provider = new GymSduiProvider(store, Clock.systemUTC());

    @Test
    void servesCreateTrainingScreenAndNothingElseYet() {
        assertEquals("create_training", provider.screens().entryScreen());
        Map<String, Object> screen = provider.screen("create_training", Map.of(), null).orElseThrow();
        assertEquals("screen", screen.get("type"));
        assertEquals("gym.create_training", screen.get("id"));
        assertTrue(provider.screen("train", Map.of(), null).isEmpty());
    }

    @Test
    void screenBindsMatchWhatTheActionReads() {
        String json = provider.screen("create_training", Map.of(), null).orElseThrow().toString();
        for (String bind : List.of("bind=exercises", "bind=exercise", "bind=series", "bind=reps", "bind=weight",
                "bind=newSchema", "bind=schemaId", "bind=name", "submit=create_training",
                "optionsSource=exercises", "optionsSource=schemas")) {
            assertTrue(json.contains(bind), bind);
        }
    }

    @Test
    void options() {
        assertEquals(List.of(new SduiOption("Przysiad", "Przysiad"), new SduiOption("Przysiad bułgarski",
                "Przysiad bułgarski")), provider.options("exercises", " prZY ", null));
        assertEquals(3, provider.options("exercises", null, null).size());
        assertEquals(List.of(new SduiOption("4", "Nogi")), provider.options("schemas", null, null));
        assertThrows(IllegalArgumentException.class, () -> provider.options("nope", null, null));
    }

    @Test
    void routesTheCreateTrainingAction() {
        provider.action("create_training", UUID.randomUUID(), null, Map.of("name", "A",
                "exercises", List.of(Map.of("exercise", "Plank", "series", List.of(Map.of("reps", 1))))), null);

        assertEquals(2, store.records.size());
        assertThrows(IllegalArgumentException.class,
                () -> provider.action("nope", UUID.randomUUID(), null, Map.of(), null));
    }
}
