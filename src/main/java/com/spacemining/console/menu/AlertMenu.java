package com.spacemining.console.menu;

import com.spacemining.application.port.input.AlertOperations;
import com.spacemining.console.input.ConsoleInputReader;
import com.spacemining.domain.valueobject.AlertSeverity;
import com.spacemining.domain.valueobject.AlertType;

public class AlertMenu extends ConsoleMenu {
    private final AlertOperations operations;

    public AlertMenu(ConsoleInputReader input, AlertOperations operations) {
        super("Gerenciar Alertas", input);
        this.operations = operations;
        addOption("Criar alerta manual", this::create);
        addOption("Listar alertas", () -> showAll(operations.findAll()));
        addOption("Buscar alerta por ID", () -> show(operations.findById(id("alerta"))));
        addOption("Listar por missao", () -> showAll(operations.findByMissionId(id("missao"))));
        addOption("Listar nao resolvidos", () -> showAll(operations.findUnresolved()));
        addOption("Resolver alerta", () -> show(operations.resolveAlert(id("alerta"))));
        addOption("Excluir alerta", this::delete);
    }

    private void create() {
        show(operations.createAlert(
                id("missao"),
                id("robo"),
                input.readEnum("Tipo", AlertType.class),
                input.readEnum("Severidade", AlertSeverity.class),
                input.readRequiredText("Mensagem")));
    }

    private void delete() {
        operations.deleteAlert(id("alerta"));
        System.out.println("Alerta excluido.");
    }
}
