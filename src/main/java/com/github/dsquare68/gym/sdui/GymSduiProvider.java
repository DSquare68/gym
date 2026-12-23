package com.github.dsquare68.gym.sdui;

import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import com.github.dsquare68.homeforgeapi.sdui.ActionResult;
import com.github.dsquare68.homeforgeapi.sdui.SduiManifest;
import com.github.dsquare68.homeforgeapi.sdui.SduiOption;
import com.github.dsquare68.homeforgeapi.sdui.SduiProvider;
import com.github.dsquare68.homeforgeapi.user.HubUser;

/**
 * The Gym plugin's mobile screens. Only {@code create_training} so far; see
 * {@code docs/SDUI_GYM_SCREENS.md} for {@code home}, {@code train},
 * {@code history} and the stubs.
 *
 * <p>{@code user} is not used yet: gym data is not per user today (the
 * {@code TRAININGS} table has no user column), same as the old
 * {@code PostCalls}.
 */
public class GymSduiProvider implements SduiProvider {

    public static final String OPTIONS_EXERCISES = "exercises";
    public static final String OPTIONS_SCHEMAS = "schemas";

    /** Most exercise suggestions returned for one query. */
    static final int OPTIONS_LIMIT = 50;

    private final GymStore store;
    private final CreateTrainingAction createTraining;

    public GymSduiProvider(GymStore store, Clock clock) {
        this.store = store;
        this.createTraining = new CreateTrainingAction(store, clock);
    }

    @Override
    public SduiManifest screens() {
        // Entry becomes "home" once that screen exists.
        return new SduiManifest(CreateTrainingScreen.SCREEN_ID, List.of(CreateTrainingScreen.SCREEN_ID));
    }

    @Override
    public Optional<Map<String, Object>> screen(String screenId, Map<String, String> params, HubUser user) {
        return switch (screenId) {
            case CreateTrainingScreen.SCREEN_ID -> Optional.of(CreateTrainingScreen.build());
            default -> Optional.empty();
        };
    }

    @Override
    public ActionResult action(String actionId, UUID uuid, Instant occurredAt, Map<String, Object> values,
            HubUser user) {
        return switch (actionId) {
            case CreateTrainingAction.ACTION_ID -> createTraining.run(uuid, occurredAt, values);
            default -> throw new IllegalArgumentException("Unknown action: " + actionId);
        };
    }

    @Override
    public List<SduiOption> options(String source, String query, HubUser user) {
        return switch (source) {
            case OPTIONS_EXERCISES -> store.exerciseOptions(query == null ? "" : query.trim(), OPTIONS_LIMIT);
            case OPTIONS_SCHEMAS -> store.schemaOptions();
            default -> throw new IllegalArgumentException("Unknown options source: " + source);
        };
    }
}
