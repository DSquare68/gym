package com.github.dsquare68.gym.sdui;

import java.time.Instant;
import java.time.format.DateTimeParseException;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import java.util.function.Supplier;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.github.dsquare68.homeforgeapi.sdui.ActionResult;
import com.github.dsquare68.homeforgeapi.sdui.SduiProvider;
import com.github.dsquare68.homeforgeapi.sdui.SduiValidationException;
import com.github.dsquare68.homeforgeapi.user.HubUser;

/**
 * Serves an {@link SduiProvider} over REST until HUB does it generically.
 * Returned from {@code HubPluginImpl#restControllers()}, so HUB mounts these
 * under {@code /api/plugins/gym}:
 *
 * <ul>
 * <li>{@code GET  screens/{screenId}?params} -> screen JSON, 404 if unknown</li>
 * <li>{@code POST actions/{actionId}} {@code {uuid, occurredAt, values}} ->
 * {@code {duplicate, next}}; 422 {@code {fieldErrors}}; 400 bad uuid/date; 404 unknown action</li>
 * <li>{@code GET  options/{source}?q=} -> {@code [{value, label}]}, 404 if unknown</li>
 * </ul>
 *
 * <p>Written against the SPI only, so it can move to HUB as is.
 */
@RestController
public class GymSduiController {

    private final SduiProvider provider;
    private final Supplier<HubUser> currentUser;

    /** @param currentUser the logged-in user, or {@code null} when there is none */
    public GymSduiController(SduiProvider provider, Supplier<HubUser> currentUser) {
        this.provider = provider;
        this.currentUser = currentUser;
    }

    @GetMapping("/screens/{screenId}")
    public ResponseEntity<Object> screen(@PathVariable("screenId") String screenId,
            @RequestParam Map<String, String> params) {
        return provider.screen(screenId, params, currentUser.get())
                .<ResponseEntity<Object>>map(ResponseEntity::ok)
                .orElseGet(() -> error(HttpStatus.NOT_FOUND, "Unknown screen: " + screenId));
    }

    @PostMapping("/actions/{actionId}")
    public ResponseEntity<Object> action(@PathVariable("actionId") String actionId,
            @RequestBody Map<String, Object> body) {
        UUID uuid;
        Instant occurredAt;
        try {
            uuid = body.get("uuid") == null ? null : UUID.fromString(body.get("uuid").toString());
            occurredAt = body.get("occurredAt") == null ? null : Instant.parse(body.get("occurredAt").toString());
        } catch (IllegalArgumentException | DateTimeParseException e) {
            return error(HttpStatus.BAD_REQUEST, "Bad uuid or occurredAt: " + e.getMessage());
        }
        @SuppressWarnings("unchecked")
        Map<String, Object> values = body.get("values") instanceof Map<?, ?> m ? (Map<String, Object>) m : Map.of();
        try {
            ActionResult result = provider.action(actionId, uuid, occurredAt, values, currentUser.get());
            Map<String, Object> response = new LinkedHashMap<>();
            response.put("duplicate", result.alreadySaved());
            response.put("next", result.next());
            return ResponseEntity.ok(response);
        } catch (SduiValidationException e) {
            return ResponseEntity.status(422).body(Map.of("fieldErrors", e.fieldErrors()));
        } catch (IllegalArgumentException e) {
            return error(HttpStatus.NOT_FOUND, e.getMessage());
        }
    }

    @GetMapping("/options/{source}")
    public ResponseEntity<Object> options(@PathVariable("source") String source,
            @RequestParam(name = "q", required = false) String query) {
        try {
            return ResponseEntity.ok(provider.options(source, query, currentUser.get()));
        } catch (IllegalArgumentException e) {
            return error(HttpStatus.NOT_FOUND, e.getMessage());
        }
    }

    private static ResponseEntity<Object> error(HttpStatus status, String message) {
        return ResponseEntity.status(status).body(Map.of("error", message));
    }
}
