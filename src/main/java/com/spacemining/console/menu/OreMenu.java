package com.spacemining.console.menu;

import com.spacemining.application.port.input.OreOperations;
import com.spacemining.console.input.ConsoleInputReader;
import com.spacemining.domain.valueobject.OreRarity;

public class OreMenu extends ConsoleMenu {
    private final OreOperations operations;

    public OreMenu(ConsoleInputReader input, OreOperations operations) {
        super("Gerenciar Minerios", input);
        this.operations = operations;
        addOption("Cadastrar minerio", this::create);
        addOption("Listar minerios", () -> showAll(operations.findAll()));
        addOption("Buscar minerio por ID", () -> show(operations.findById(id("minerio"))));
        addOption("Atualizar minerio", this::update);
        addOption("Excluir minerio", this::delete);
    }

    private void create() {
        show(operations.createOre(
                input.readRequiredText("Nome"),
                input.readRequiredText("Composicao quimica"),
                input.readEnum("Raridade", OreRarity.class),
                input.readBigDecimal("Valor estimado por kg")));
    }

    private void update() {
        show(operations.updateOre(
                id("minerio"),
                input.readRequiredText("Nome"),
                input.readRequiredText("Composicao quimica"),
                input.readEnum("Raridade", OreRarity.class),
                input.readBigDecimal("Valor estimado por kg")));
    }

    private void delete() {
        operations.deleteOre(id("minerio"));
        System.out.println("Minerio excluido.");
    }
}
