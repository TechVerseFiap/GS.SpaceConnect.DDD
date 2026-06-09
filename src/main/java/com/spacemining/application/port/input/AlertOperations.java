package com.spacemining.application.port.input;

import com.spacemining.domain.entity.Alert;
import com.spacemining.domain.valueobject.AlertSeverity;
import com.spacemining.domain.valueobject.AlertType;

import java.util.List;

public interface AlertOperations {
    Alert createAlert(String missionId, String robotId, AlertType type,
                      AlertSeverity severity, String message);
    Alert resolveAlert(String alertId);
    Alert findById(String alertId);
    List<Alert> findAll();
    List<Alert> findByMissionId(String missionId);
    List<Alert> findUnresolved();
    void deleteAlert(String alertId);
}
