package com.spacemining.application.port.output;

import com.spacemining.domain.entity.Telemetry;
import java.util.List;
import java.util.Optional;

public interface TelemetryRepositoryPort {
    Telemetry save(Telemetry telemetry);
    Optional<Telemetry> findById(String telemetryId);
    List<Telemetry> findAll();
    List<Telemetry> findByRobotId(String robotId);
    List<Telemetry> findByMissionId(String missionId);
    void deleteById(String telemetryId);
}
