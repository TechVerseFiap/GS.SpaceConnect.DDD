package com.spacemining.config;

import com.spacemining.application.usecase.AlertUseCase;
import com.spacemining.application.usecase.CelestialBodyUseCase;
import com.spacemining.application.usecase.ExtractionUseCase;
import com.spacemining.application.usecase.MissionUseCase;
import com.spacemining.application.usecase.OreUseCase;
import com.spacemining.application.usecase.ReportUseCase;
import com.spacemining.application.usecase.RobotUseCase;
import com.spacemining.application.usecase.TelemetryUseCase;
import com.spacemining.domain.valueobject.AlertSeverity;
import com.spacemining.domain.valueobject.AlertType;
import com.spacemining.domain.valueobject.CelestialBodyType;
import com.spacemining.domain.valueobject.OreRarity;
import com.spacemining.domain.valueobject.TelemetryOperationalStatus;

import java.math.BigDecimal;
import java.time.LocalDate;

public class SampleDataInitializer {
    private final RobotUseCase robots;
    private final CelestialBodyUseCase celestialBodies;
    private final OreUseCase ores;
    private final MissionUseCase missions;
    private final ExtractionUseCase extractions;
    private final TelemetryUseCase telemetries;
    private final AlertUseCase alerts;
    private final ReportUseCase reports;

    public SampleDataInitializer(
            RobotUseCase robots,
            CelestialBodyUseCase celestialBodies,
            OreUseCase ores,
            MissionUseCase missions,
            ExtractionUseCase extractions,
            TelemetryUseCase telemetries,
            AlertUseCase alerts,
            ReportUseCase reports) {
        this.robots = robots;
        this.celestialBodies = celestialBodies;
        this.ores = ores;
        this.missions = missions;
        this.extractions = extractions;
        this.telemetries = telemetries;
        this.alerts = alerts;
        this.reports = reports;
    }

    public void initializeWhenDatabaseIsEmpty() {
        if (!robots.findAll().isEmpty() || !missions.findAll().isEmpty()) {
            return;
        }

        var moon = celestialBodies.create("Moon", CelestialBodyType.MOON, "Earth natural satellite");
        var mars = celestialBodies.create("Mars", CelestialBodyType.PLANET, "Fourth planet from the Sun");

        var alpha = robots.createRobot(
                "SN-001-ALPHA", "Driller-X9", "AstroTech",
                new BigDecimal("5000"), new BigDecimal("200"));
        var beta = robots.createRobot(
                "SN-002-BETA", "Driller-X9", "AstroTech",
                new BigDecimal("5000"), new BigDecimal("200"));
        robots.createRobot(
                "SN-003-GAMMA", "Crawler-M3", "OrbitalRobo",
                new BigDecimal("8000"), new BigDecimal("350"));

        var helium3 = ores.createOre(
                "Helium-3", "He-3", OreRarity.LEGENDARY, new BigDecimal("15000000"));
        var ironOxide = ores.createOre(
                "Iron Oxide", "Fe2O3", OreRarity.COMMON, new BigDecimal("0.15"));
        ores.createOre("Nickel", "Ni", OreRarity.UNCOMMON, new BigDecimal("14"));
        ores.createOre("Platinum", "Pt", OreRarity.RARE, new BigDecimal("29000"));

        var lunarMission = missions.createMission(
                "Lunar Alpha-1", moon.getId(), LocalDate.now().minusDays(10),
                "Extract helium-3 and iron ore from Mare Imbrium.");
        missions.assignRobot(lunarMission.getMissionId(), alpha.getRobotId());
        missions.assignRobot(lunarMission.getMissionId(), beta.getRobotId());
        missions.startMission(lunarMission.getMissionId());

        extractions.registerExtraction(
                lunarMission.getMissionId(), alpha.getRobotId(), helium3.getOreId(),
                0.005, 23.456789, 15.123456, -200.50, "Small He-3 pocket near crater rim.");
        extractions.registerExtraction(
                lunarMission.getMissionId(), beta.getRobotId(), ironOxide.getOreId(),
                520.30, 23.512, 15.2, -195, "Dense iron oxide layer, depth 2m.");

        telemetries.receiveTelemetry(
                alpha.getRobotId(), lunarMission.getMissionId(),
                87.5, 42.3, 0.45, -65.2, TelemetryOperationalStatus.NORMAL);
        telemetries.receiveTelemetry(
                beta.getRobotId(), lunarMission.getMissionId(),
                9.5, 68.9, 0, -80.1, TelemetryOperationalStatus.CRITICAL);
        alerts.createAlert(
                lunarMission.getMissionId(), alpha.getRobotId(),
                AlertType.RADIATION_HIGH, AlertSeverity.MEDIUM,
                "Radiation level above 30 mSv in extraction zone.");

        missions.createMission(
                "Mars Olympus-3", mars.getId(), LocalDate.now().plusDays(30),
                "Survey and extract iron near Olympus Mons.");
        reports.generateReport(lunarMission.getMissionId());
    }
}
