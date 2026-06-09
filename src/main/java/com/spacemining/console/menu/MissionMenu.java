package com.spacemining.console.menu;

import com.spacemining.application.port.input.MissionOperations;
import com.spacemining.console.input.ConsoleInputReader;
import com.spacemining.domain.valueobject.MissionStatus;

public class MissionMenu extends ConsoleMenu {
    private final MissionOperations operations;

    public MissionMenu(ConsoleInputReader input, MissionOperations operations) {
        super("Gerenciar Missoes", input);
        this.operations = operations;
        addOption("Cadastrar missao", this::create);
        addOption("Listar missoes", () -> showAll(operations.findAll()));
        addOption("Buscar missao por ID", () -> show(operations.findById(id("missao"))));
        addOption("Listar por status", this::findByStatus);
        addOption("Atualizar missao", this::update);
        addOption("Designar robo", this::assignRobot);
        addOption("Iniciar missao", () -> show(operations.startMission(id("missao"))));
        addOption("Concluir missao", () -> show(operations.completeMission(id("missao"))));
        addOption("Cancelar missao", () -> show(operations.cancelMission(id("missao"))));
        addOption("Excluir missao", this::delete);
    }

    private void create() {
        show(operations.createMission(
                input.readRequiredText("Nome"),
                input.readRequiredText("ID do corpo celeste"),
                input.readDate("Data planejada"),
                input.readText("Objetivos")));
    }

    private void findByStatus() {
        showAll(operations.findByStatus(input.readEnum("Status", MissionStatus.class)));
    }

    private void update() {
        show(operations.updateMission(
                id("missao"),
                input.readRequiredText("Novo nome"),
                input.readText("Novos objetivos")));
    }

    private void assignRobot() {
        show(operations.assignRobot(id("missao"), id("robo")));
        System.out.println("Robo designado para a missao.");
    }

    private void delete() {
        operations.deleteMission(id("missao"));
        System.out.println("Missao excluida.");
    }
}
