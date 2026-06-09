package com.spacemining.application.usecase;

import com.spacemining.domain.entity.CelestialBody;
import com.spacemining.domain.entity.Robot;
import com.spacemining.domain.exception.BusinessRuleException;
import com.spacemining.domain.service.MissionLifecycleService;
import com.spacemining.domain.valueobject.CelestialBodyType;
import com.spacemining.domain.valueobject.MissionStatus;
import com.spacemining.domain.valueobject.RobotStatus;
import com.spacemining.support.InMemoryRepositories;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class MissionUseCaseTest {
    private final InMemoryRepositories.Missions missions = new InMemoryRepositories.Missions();
    private final InMemoryRepositories.CelestialBodies bodies = new InMemoryRepositories.CelestialBodies();
    private final InMemoryRepositories.Robots robots = new InMemoryRepositories.Robots();
    private final InMemoryRepositories.Alerts alerts = new InMemoryRepositories.Alerts();
    private final InMemoryRepositories.Assignments assignments = new InMemoryRepositories.Assignments();
    private final MissionUseCase useCase = new MissionUseCase(
            missions, bodies, robots, alerts, assignments, new MissionLifecycleService());
    private CelestialBody moon;
    private Robot robot;

    @BeforeEach
    void setUp() {
        moon = bodies.save(new CelestialBody("Moon", CelestialBodyType.MOON, "Natural satellite"));
        robot = robots.save(new Robot(
                "SN-MISSION", "Driller", "AstroTech",
                new BigDecimal("5000"), new BigDecimal("200")));
    }

    @Test
    void assignsRobotAndCompletesMission() {
        var mission = useCase.createMission(
                "Lunar Alpha", moon.getId(), LocalDate.now(), "Extract helium-3");

        useCase.assignRobot(mission.getMissionId(), robot.getRobotId());
        useCase.startMission(mission.getMissionId());
        useCase.completeMission(mission.getMissionId());

        assertEquals(MissionStatus.COMPLETED, mission.getStatus());
        assertEquals(RobotStatus.STANDBY, robot.getStatus());
    }

    @Test
    void cannotStartWithoutAssignedRobot() {
        var mission = useCase.createMission(
                "Lunar Alpha", moon.getId(), LocalDate.now(), "Survey");

        assertThrows(BusinessRuleException.class,
                () -> useCase.startMission(mission.getMissionId()));
    }
}
