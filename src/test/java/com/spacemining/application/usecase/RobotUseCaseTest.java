package com.spacemining.application.usecase;

import com.spacemining.domain.exception.BusinessRuleException;
import com.spacemining.domain.valueobject.RobotStatus;
import com.spacemining.support.InMemoryRepositories;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class RobotUseCaseTest {
    private final InMemoryRepositories.Robots repository = new InMemoryRepositories.Robots();
    private final RobotUseCase useCase = new RobotUseCase(repository);

    @Test
    void createsAndUpdatesRobot() {
        var robot = useCase.createRobot(
                "SN-001", "Driller", "AstroTech",
                new BigDecimal("5000"), new BigDecimal("200"));

        useCase.updateRobot(robot.getRobotId(), "Driller-X", "Orbital");
        useCase.updateStatus(robot.getRobotId(), RobotStatus.MAINTENANCE);

        assertEquals("Driller-X", useCase.findById(robot.getRobotId()).getModel());
        assertEquals(RobotStatus.MAINTENANCE, useCase.findById(robot.getRobotId()).getStatus());
    }

    @Test
    void rejectsDuplicateSerialNumber() {
        useCase.createRobot(
                "SN-001", "Driller", "AstroTech",
                new BigDecimal("5000"), new BigDecimal("200"));

        assertThrows(BusinessRuleException.class, () -> useCase.createRobot(
                "SN-001", "Other", "Other",
                new BigDecimal("1000"), new BigDecimal("50")));
    }
}
