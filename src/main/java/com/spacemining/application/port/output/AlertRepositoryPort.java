package com.spacemining.application.port.output;

import com.spacemining.domain.entity.Alert;
import com.spacemining.domain.valueobject.AlertSeverity;
import java.util.List;
import java.util.Optional;

public interface AlertRepositoryPort {
    Alert save(Alert alert);
    Optional<Alert> findById(String alertId);
    List<Alert> findAll();
    List<Alert> findByMissionId(String missionId);
    List<Alert> findByResolved(boolean resolved);
    long countBySeverityAndResolvedAndMissionId(AlertSeverity severity, boolean resolved, String missionId);
    void deleteById(String alertId);
}
