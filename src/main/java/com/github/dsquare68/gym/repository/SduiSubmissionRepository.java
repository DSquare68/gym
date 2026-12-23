package com.github.dsquare68.gym.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.github.dsquare68.gym.entity.SduiSubmission;

/** Uuids of SDUI submits already saved (idempotency). */
public interface SduiSubmissionRepository extends JpaRepository<SduiSubmission, UUID> {
}
