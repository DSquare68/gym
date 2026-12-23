package com.github.dsquare68.gym.entity;

import java.time.Instant;
import java.util.UUID;

import org.springframework.data.domain.Persistable;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;

/**
 * One saved SDUI submit, keyed by the uuid the phone generated. Makes retried
 * submits a no-op: written in the same transaction as the data it saved.
 */
@Entity
@Table(schema = "gym_schema", name = "sdui_submissions")
public class SduiSubmission implements Persistable<UUID> {

    @Id
    private UUID uuid;

    @Column(name = "action_id", nullable = false, length = 64)
    private String actionId;

    @Column(name = "received_at", nullable = false)
    private Instant receivedAt;

    /** {@code ID_TRAINING} of the rows this submit created. */
    @Column(name = "id_training")
    private Long idTraining;

    /** Always inserted, never merged: a second insert of the same uuid must fail on the key. */
    @Transient
    private boolean isNew = true;

    /** JPA. */
    protected SduiSubmission() {
        this.isNew = false;
    }

    public SduiSubmission(UUID uuid, String actionId, Instant receivedAt, Long idTraining) {
        this.uuid = uuid;
        this.actionId = actionId;
        this.receivedAt = receivedAt;
        this.idTraining = idTraining;
    }

    @Override
    public UUID getId() {
        return uuid;
    }

    @Override
    public boolean isNew() {
        return isNew;
    }

    public String getActionId() {
        return actionId;
    }

    public Instant getReceivedAt() {
        return receivedAt;
    }

    public Long getIdTraining() {
        return idTraining;
    }
}
