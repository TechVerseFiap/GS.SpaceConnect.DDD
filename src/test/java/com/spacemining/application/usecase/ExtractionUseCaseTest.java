package com.spacemining.application.usecase;

import com.spacemining.domain.entity.CelestialBody;
import com.spacemining.domain.entity.Mission;
import com.spacemining.domain.entity.Ore;
import com.spacemining.domain.entity.Robot;
import com.spacemining.domain.exception.BusinessRuleException;
import com.spacemining.domain.service.ExtractionValidationService;
import com.spacemining.domain.valueobject.CelestialBodyType;
import com.spacemining.domain.valueobject.OreRarity;
import com.spacemining.domain.valueobject.RobotStatus;
import com.spacemining.support.InMemoryRepositories;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ExtractionUseCaseTest {
    private final InMemoryRepositories.Extractions extractions = new InMemoryRepositories.Extractions();
    private final InMemoryRepositories.Missions missions = new InMemoryRepositories.Missions();
    private final InMemoryRepositories.Robots robots = new InMemoryRepositories.Robots();
    private final InMemoryRepositories.Ores ores = new InMemoryRepositories.Ores();
    private final ExtractionUseCase useCase = new ExtractionUseCase(
            extractions, missions, robots, ores, new ExtractionValidationService());
    private Mission mission;
    private Robot robot;
    private Ore ore;

    @BeforeEach
    void setUp() {
        var body = new CelestialBody("Moon", CelestialBodyType.MOON, "");
        mission = missions.save(new Mission("Lunar", body.getId(), LocalDate.now(), "Extract"));
        robot = robots.save(new Robot(
                "SN-EX", "Driller", "AstroTech",
                new BigDecimal("5000"), new BigDecimal("200")));
        ore = ores.save(new Ore("Helium-3", "He-3", OreRarity.LEGENDARY, new BigDecimal("1000")));
    }

    @Test
    void registersExtractionForActiveMissionAndOperatingRobot() {
        mission.start();
        robot.transitionTo(RobotStatus.OPERATING);

        var extraction = useCase.registerExtraction(
                mission.getMissionId(), robot.getRobotId(), ore.getOreId(),
                2.5, 10, 20, -5, "Sample");

        assertEquals(new BigDecimal("2.5000"), extraction.getQuantity().valueKg());
    }

    @Test
    void rejectsExtractionForPlannedMission() {
        assertThrows(BusinessRuleException.class, () -> useCase.registerExtraction(
                mission.getMissionId(), robot.getRobotId(), ore.getOreId(),
                2.5, 10, 20, -5, "Sample"));
    }
}
