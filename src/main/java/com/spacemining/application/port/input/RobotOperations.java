package com.spacemining.application.port.input;

import com.spacemining.domain.entity.Robot;
import com.spacemining.domain.valueobject.RobotStatus;

import java.math.BigDecimal;
import java.util.List;

public interface RobotOperations {
    Robot createRobot(String serialNumber, String model, String manufacturer,
                      BigDecimal batteryCapacityWh, BigDecimal payloadCapacityKg);
    Robot findById(String robotId);
    List<Robot> findAll();
    List<Robot> findByStatus(RobotStatus status);
    Robot updateStatus(String robotId, RobotStatus newStatus);
    Robot updateRobot(String robotId, String model, String manufacturer);
    void deleteRobot(String robotId);
}
