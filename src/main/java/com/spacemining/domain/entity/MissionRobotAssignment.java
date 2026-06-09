package com.spacemining.domain.entity;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

public record MissionRobotAssignment(
        String assignmentId,
        String missionId,
        String robotId,
        LocalDateTime assignedAt) {

    public MissionRobotAssignment {
        Objects.requireNonNull(assignmentId, "Assignment ID is required");
        Objects.requireNonNull(missionId, "Mission ID is required");
        Objects.requireNonNull(robotId, "Robot ID is required");
        Objects.requireNonNull(assignedAt, "Assignment date is required");
    }

    public static MissionRobotAssignment create(String missionId, String robotId) {
        return new MissionRobotAssignment(
                UUID.randomUUID().toString(), missionId, robotId, LocalDateTime.now());
    }
}
