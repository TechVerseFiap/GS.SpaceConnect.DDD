package com.spacemining.console.menu;

import com.spacemining.application.port.input.CelestialBodyOperations;
import com.spacemining.console.input.ConsoleInputReader;
import com.spacemining.domain.valueobject.CelestialBodyType;

public class CelestialBodyMenu extends ConsoleMenu {
    private final CelestialBodyOperations operations;

    public CelestialBodyMenu(ConsoleInputReader input, CelestialBodyOperations operations) {
        super("Gerenciar Corpos Celestes", input);
        this.operations = operations;
        addOption("Cadastrar corpo celeste", this::create);
        addOption("Listar corpos celestes", () -> showAll(operations.findAll()));
        addOption("Buscar corpo celeste por ID", () -> show(operations.findById(id("corpo celeste"))));
        addOption("Atualizar corpo celeste", this::update);
        addOption("Excluir corpo celeste", this::delete);
    }

    private void create() {
        show(operations.create(
                input.readRequiredText("Nome"),
                input.readEnum("Tipo", CelestialBodyType.class),
                input.readText("Descricao")));
    }

    private void update() {
        show(operations.update(
                id("corpo celeste"),
                input.readRequiredText("Nome"),
                input.readEnum("Tipo", CelestialBodyType.class),
                input.readText("Descricao")));
    }

    private void delete() {
        operations.delete(id("corpo celeste"));
        System.out.println("Corpo celeste excluido.");
    }
}
