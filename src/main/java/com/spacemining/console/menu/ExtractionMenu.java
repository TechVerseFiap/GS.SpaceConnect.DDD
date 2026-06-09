package com.spacemining.console.menu;

import com.spacemining.application.port.input.ExtractionOperations;
import com.spacemining.console.input.ConsoleInputReader;

public class ExtractionMenu extends ConsoleMenu {
    private final ExtractionOperations operations;

    public ExtractionMenu(ConsoleInputReader input, ExtractionOperations operations) {
        super("Gerenciar Extracoes", input);
        this.operations = operations;
        addOption("Registrar extracao", this::create);
        addOption("Listar extracoes", () -> showAll(operations.findAll()));
        addOption("Buscar extracao por ID", () -> show(operations.findById(id("extracao"))));
        addOption("Listar por missao", () -> showAll(operations.findByMissionId(id("missao"))));
        addOption("Listar por robo", () -> showAll(operations.findByRobotId(id("robo"))));
        addOption("Atualizar observacoes", this::updateNotes);
        addOption("Excluir extracao", this::delete);
    }

    private void create() {
        show(operations.registerExtraction(
                id("missao"),
                id("robo"),
                id("minerio"),
                input.readDouble("Quantidade (kg)"),
                input.readDouble("Latitude"),
                input.readDouble("Longitude"),
                input.readDouble("Altitude"),
                input.readText("Observacoes")));
    }

    private void updateNotes() {
        show(operations.updateNotes(id("extracao"), input.readText("Novas observacoes")));
    }

    private void delete() {
        operations.deleteExtraction(id("extracao"));
        System.out.println("Extracao excluida.");
    }
}
