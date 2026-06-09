package com.spacemining.application.usecase;

import com.spacemining.application.port.input.RobotOperations;
import com.spacemining.application.port.output.RobotRepositoryPort;
import com.spacemining.domain.entity.Robot;
import com.spacemining.domain.exception.BusinessRuleException;
import com.spacemining.domain.exception.EntityNotFoundException;
import com.spacemining.domain.valueobject.RobotStatus;

import java.math.BigDecimal;
import java.util.List;

/**
 * USE CASE – RobotUseCase
 * Orquestra operações de domínio sobre robôs.
 * Camada de aplicação: coordena domínio e repositórios.
 * Demonstra: Casos de Uso DDD, Inversão de Dependência
 */
public class RobotUseCase implements RobotOperations {

    private final RobotRepositoryPort robotRepository;

    public RobotUseCase(RobotRepositoryPort robotRepository) {
        this.robotRepository = robotRepository;
    }

    public Robot createRobot(String serialNumber, String model, String manufacturer,
                              BigDecimal batteryCapacityWh, BigDecimal payloadCapacityKg) {
        if (robotRepository.existsBySerialNumber(serialNumber)) {
            throw new BusinessRuleException("Robot with serial number [%s] already exists".formatted(serialNumber));
        }
        Robot robot = new Robot(serialNumber, model, manufacturer, batteryCapacityWh, payloadCapacityKg);
        return robotRepository.save(robot);
    }

    public Robot findById(String robotId) {
        return robotRepository.findById(robotId)
                .orElseThrow(() -> new EntityNotFoundException("Robot", robotId));
    }

    public List<Robot> findAll() { return robotRepository.findAll(); }

    public List<Robot> findByStatus(RobotStatus status) { return robotRepository.findByStatus(status); }

    public Robot updateStatus(String robotId, RobotStatus newStatus) {
        Robot robot = findById(robotId);
        robot.transitionTo(newStatus);
        return robotRepository.save(robot);
    }

    public Robot updateRobot(String robotId, String model, String manufacturer) {
        // Reconstruction is needed since model/manufacturer aren't mutable via domain method
        // We re-create with same identity — simplified for the academic scope
        Robot robot = findById(robotId);
        robot.updateIdentification(model, manufacturer);
        return robotRepository.save(robot);
    }

    public void deleteRobot(String robotId) {
        Robot robot = findById(robotId);
        if (robot.getStatus().isOperating()) {
            throw new BusinessRuleException("Cannot delete an OPERATING robot. Change its status first.");
        }
        robotRepository.deleteById(robotId);
    }
}
