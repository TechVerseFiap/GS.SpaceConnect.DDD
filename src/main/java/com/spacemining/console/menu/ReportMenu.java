package com.spacemining.console.menu;

import com.spacemining.application.port.input.ReportOperations;
import com.spacemining.console.input.ConsoleInputReader;

public class ReportMenu extends ConsoleMenu {
    private final ReportOperations operations;

    public ReportMenu(ConsoleInputReader input, ReportOperations operations) {
        super("Gerenciar Relatorios", input);
        this.operations = operations;
        addOption("Gerar relatorio de missao", () -> show(operations.generateReport(id("missao"))));
        addOption("Listar relatorios", () -> showAll(operations.findAll()));
        addOption("Buscar relatorio por ID", () -> show(operations.findById(id("relatorio"))));
        addOption("Listar por missao", () -> showAll(operations.findByMissionId(id("missao"))));
        addOption("Enviar relatorio", () -> show(operations.sendReport(id("relatorio"))));
        addOption("Confirmar recebimento", () -> show(operations.acknowledgeReport(id("relatorio"))));
        addOption("Excluir relatorio", this::delete);
    }

    private void delete() {
        operations.deleteReport(id("relatorio"));
        System.out.println("Relatorio excluido.");
    }
}
