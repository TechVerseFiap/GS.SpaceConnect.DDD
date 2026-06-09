package com.spacemining.console.menu;

import com.spacemining.application.port.input.TelemetryOperations;
import com.spacemining.console.input.ConsoleInputReader;
import com.spacemining.domain.valueobject.TelemetryOperationalStatus;

public class TelemetryMenu extends ConsoleMenu {
    private final TelemetryOperations operations;

    public TelemetryMenu(ConsoleInputReader input, TelemetryOperations operations) {
        super("Gerenciar Telemetrias", input);
        this.operations = operations;
        addOption("Registrar telemetria", this::create);
        addOption("Listar telemetrias", () -> showAll(operations.findAll()));
        addOption("Buscar telemetria por ID", () -> show(operations.findById(id("telemetria"))));
        addOption("Listar por missao", () -> showAll(operations.findByMissionId(id("missao"))));
        addOption("Listar por robo", () -> showAll(operations.findByRobotId(id("robo"))));
        addOption("Corrigir telemetria", this::correct);
        addOption("Excluir telemetria", this::delete);
    }

    private void correct() {
        show(operations.correctTelemetry(
                id("telemetria"),
                input.readDouble("Bateria (%)"),
                input.readDouble("Temperatura interna (C)"),
                input.readDouble("Velocidade (m/s)"),
                input.readDouble("Sinal (dBm)"),
                input.readEnum("Status operacional", TelemetryOperationalStatus.class)));
    }

    private void create() {
        show(operations.receiveTelemetry(
                id("robo"),
                id("missao"),
                input.readDouble("Bateria (%)"),
                input.readDouble("Temperatura interna (C)"),
                input.readDouble("Velocidade (m/s)"),
                input.readDouble("Sinal (dBm)"),
                input.readEnum("Status operacional", TelemetryOperationalStatus.class)));
        System.out.println("Alertas operacionais foram avaliados automaticamente.");
    }

    private void delete() {
        operations.deleteTelemetry(id("telemetria"));
        System.out.println("Telemetria excluida.");
    }
}
