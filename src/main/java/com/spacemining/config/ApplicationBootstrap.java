package com.spacemining.config;

import com.spacemining.application.usecase.AlertUseCase;
import com.spacemining.application.usecase.CelestialBodyUseCase;
import com.spacemining.application.usecase.EnvironmentalConditionUseCase;
import com.spacemining.application.usecase.ExtractionUseCase;
import com.spacemining.application.usecase.MissionUseCase;
import com.spacemining.application.usecase.OreUseCase;
import com.spacemining.application.usecase.ReportUseCase;
import com.spacemining.application.usecase.RobotUseCase;
import com.spacemining.application.usecase.TelemetryUseCase;
import com.spacemining.console.ConsoleApplication;
import com.spacemining.console.input.ConsoleInputReader;
import com.spacemining.console.menu.AlertMenu;
import com.spacemining.console.menu.CelestialBodyMenu;
import com.spacemining.console.menu.ConsoleMenu;
import com.spacemining.console.menu.EnvironmentalConditionMenu;
import com.spacemining.console.menu.ExtractionMenu;
import com.spacemining.console.menu.MissionMenu;
import com.spacemining.console.menu.OreMenu;
import com.spacemining.console.menu.ReportMenu;
import com.spacemining.console.menu.RobotMenu;
import com.spacemining.console.menu.TelemetryMenu;
import com.spacemining.domain.service.AlertGenerationService;
import com.spacemining.domain.service.ExtractionValidationService;
import com.spacemining.domain.service.MissionLifecycleService;
import com.spacemining.domain.service.ReportConsolidationService;
import com.spacemining.infrastructure.database.DatabaseConnectionFactory;
import com.spacemining.infrastructure.database.DatabaseInitializer;
import com.spacemining.infrastructure.persistence.jdbc.JdbcAlertRepository;
import com.spacemining.infrastructure.persistence.jdbc.JdbcCelestialBodyRepository;
import com.spacemining.infrastructure.persistence.jdbc.JdbcEnvironmentalConditionRepository;
import com.spacemining.infrastructure.persistence.jdbc.JdbcExtractionRepository;
import com.spacemining.infrastructure.persistence.jdbc.JdbcMissionRepository;
import com.spacemining.infrastructure.persistence.jdbc.JdbcMissionRobotRepository;
import com.spacemining.infrastructure.persistence.jdbc.JdbcOreRepository;
import com.spacemining.infrastructure.persistence.jdbc.JdbcReportRepository;
import com.spacemining.infrastructure.persistence.jdbc.JdbcRobotRepository;
import com.spacemining.infrastructure.persistence.jdbc.JdbcTelemetryRepository;

import java.util.List;
import java.util.Scanner;

public class ApplicationBootstrap {
    public ConsoleApplication start() {
        DatabaseConnectionFactory connectionFactory = new DatabaseConnectionFactory();
        new DatabaseInitializer(connectionFactory).initialize();

        var robotRepository = new JdbcRobotRepository(connectionFactory);
        var celestialBodyRepository = new JdbcCelestialBodyRepository(connectionFactory);
        var oreRepository = new JdbcOreRepository(connectionFactory);
        var missionRepository = new JdbcMissionRepository(connectionFactory);
        var missionRobotRepository = new JdbcMissionRobotRepository(connectionFactory);
        var extractionRepository = new JdbcExtractionRepository(connectionFactory);
        var telemetryRepository = new JdbcTelemetryRepository(connectionFactory);
        var alertRepository = new JdbcAlertRepository(connectionFactory);
        var reportRepository = new JdbcReportRepository(connectionFactory);
        var conditionRepository = new JdbcEnvironmentalConditionRepository(connectionFactory);

        var robotUseCase = new RobotUseCase(robotRepository);
        var oreUseCase = new OreUseCase(oreRepository);
        var alertUseCase = new AlertUseCase(
                alertRepository, telemetryRepository, new AlertGenerationService());
        var telemetryUseCase = new TelemetryUseCase(telemetryRepository, alertUseCase);
        var missionUseCase = new MissionUseCase(
                missionRepository,
                celestialBodyRepository,
                robotRepository,
                alertRepository,
                missionRobotRepository,
                new MissionLifecycleService());
        var extractionUseCase = new ExtractionUseCase(
                extractionRepository,
                missionRepository,
                robotRepository,
                oreRepository,
                new ExtractionValidationService());
        var reportUseCase = new ReportUseCase(
                reportRepository,
                missionRepository,
                extractionRepository,
                alertRepository,
                new ReportConsolidationService());
        var celestialBodyUseCase = new CelestialBodyUseCase(
                celestialBodyRepository, missionRepository);
        var environmentalConditionUseCase = new EnvironmentalConditionUseCase(
                conditionRepository, missionRepository);

        new SampleDataInitializer(
                robotUseCase,
                celestialBodyUseCase,
                oreUseCase,
                missionUseCase,
                extractionUseCase,
                telemetryUseCase,
                alertUseCase,
                reportUseCase).initializeWhenDatabaseIsEmpty();

        ConsoleInputReader input = new ConsoleInputReader(new Scanner(System.in));
        List<ConsoleMenu> menus = List.of(
                new RobotMenu(input, robotUseCase),
                new CelestialBodyMenu(input, celestialBodyUseCase),
                new OreMenu(input, oreUseCase),
                new MissionMenu(input, missionUseCase),
                new ExtractionMenu(input, extractionUseCase),
                new TelemetryMenu(input, telemetryUseCase),
                new AlertMenu(input, alertUseCase),
                new ReportMenu(input, reportUseCase),
                new EnvironmentalConditionMenu(input, environmentalConditionUseCase));

        return new ConsoleApplication(input, menus, List.of(
                "Gerenciar Robos",
                "Gerenciar Corpos Celestes",
                "Gerenciar Minerios",
                "Gerenciar Missoes",
                "Gerenciar Extracoes",
                "Gerenciar Telemetrias",
                "Gerenciar Alertas",
                "Gerenciar Relatorios",
                "Gerenciar Condicoes Ambientais"));
    }
}
