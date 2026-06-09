package com.spacemining.console.menu;

import com.spacemining.application.port.input.RobotOperations;
import com.spacemining.console.input.ConsoleInputReader;
import com.spacemining.domain.valueobject.RobotStatus;

public class RobotMenu extends ConsoleMenu {
    private final RobotOperations operations;

    public RobotMenu(ConsoleInputReader input, RobotOperations operations) {
        super("Gerenciar Robos", input);
        this.operations = operations;
        addOption("Cadastrar robo", this::create);
        addOption("Listar robos", () -> showAll(operations.findAll()));
        addOption("Buscar robo por ID", () -> show(operations.findById(id("robo"))));
        addOption("Listar por status", this::findByStatus);
        addOption("Atualizar modelo e fabricante", this::update);
        addOption("Alterar status", this::updateStatus);
        addOption("Excluir robo", this::delete);
    }

    private void create() {
        show(operations.createRobot(
                input.readRequiredText("Numero de serie"),
                input.readRequiredText("Modelo"),
                input.readRequiredText("Fabricante"),
                input.readBigDecimal("Capacidade da bateria (Wh)"),
                input.readBigDecimal("Capacidade de carga (kg)")));
    }

    private void findByStatus() {
        showAll(operations.findByStatus(input.readEnum("Status", RobotStatus.class)));
    }

    private void update() {
        show(operations.updateRobot(
                id("robo"),
                input.readRequiredText("Novo modelo"),
                input.readRequiredText("Novo fabricante")));
    }

    private void updateStatus() {
        show(operations.updateStatus(
                id("robo"), input.readEnum("Novo status", RobotStatus.class)));
    }

    private void delete() {
        operations.deleteRobot(id("robo"));
        System.out.println("Robo excluido.");
    }
}
