package com.spacemining.console.menu;

import com.spacemining.application.port.input.EnvironmentalConditionOperations;
import com.spacemining.console.input.ConsoleInputReader;

public class EnvironmentalConditionMenu extends ConsoleMenu {
    private final EnvironmentalConditionOperations operations;

    public EnvironmentalConditionMenu(
            ConsoleInputReader input, EnvironmentalConditionOperations operations) {
        super("Gerenciar Condicoes Ambientais", input);
        this.operations = operations;
        addOption("Registrar condicao ambiental", this::create);
        addOption("Listar condicoes ambientais", () -> showAll(operations.findAll()));
        addOption("Buscar condicao por ID", () -> show(operations.findById(id("condicao"))));
        addOption("Listar por missao", () -> showAll(operations.findByMissionId(id("missao"))));
        addOption("Corrigir condicao ambiental", this::correct);
        addOption("Excluir condicao ambiental", this::delete);
    }

    private void correct() {
        show(operations.correct(
                id("condicao"),
                input.readDouble("Latitude"),
                input.readDouble("Longitude"),
                input.readDouble("Altitude"),
                input.readDouble("Temperatura externa (C)"),
                input.readDouble("Pressao atmosferica (kPa)"),
                input.readDouble("Radiacao (mSv)"),
                input.readDouble("Velocidade do vento (m/s)")));
    }

    private void create() {
        show(operations.register(
                id("missao"),
                input.readDouble("Latitude"),
                input.readDouble("Longitude"),
                input.readDouble("Altitude"),
                input.readDouble("Temperatura externa (C)"),
                input.readDouble("Pressao atmosferica (kPa)"),
                input.readDouble("Radiacao (mSv)"),
                input.readDouble("Velocidade do vento (m/s)")));
    }

    private void delete() {
        operations.delete(id("condicao"));
        System.out.println("Condicao ambiental excluida.");
    }
}
