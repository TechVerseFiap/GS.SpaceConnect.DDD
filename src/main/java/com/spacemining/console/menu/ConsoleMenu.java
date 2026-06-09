package com.spacemining.console.menu;

import com.spacemining.console.input.ConsoleInputReader;

import java.util.ArrayList;
import java.util.List;

public abstract class ConsoleMenu {
    private final String title;
    protected final ConsoleInputReader input;
    private final List<MenuOption> options = new ArrayList<>();

    protected ConsoleMenu(String title, ConsoleInputReader input) {
        this.title = title;
        this.input = input;
    }

    protected final void addOption(String label, Runnable action) {
        options.add(new MenuOption(label, action));
    }

    public final void run() {
        int selected;
        do {
            printMenu();
            selected = input.readInt("Opcao");
            if (selected > 0 && selected <= options.size()) {
                execute(options.get(selected - 1).action());
            } else if (selected != 0) {
                System.out.println("Opcao invalida.");
            }
        } while (selected != 0);
    }

    protected final void show(Object value) {
        System.out.println(ConsoleFormatter.format(value));
    }

    protected final void showAll(List<?> values) {
        if (values.isEmpty()) {
            System.out.println("Nenhum registro encontrado.");
            return;
        }
        values.forEach(value -> System.out.println(ConsoleFormatter.format(value)));
    }

    protected final String id(String entityName) {
        return input.readRequiredText("ID de " + entityName);
    }

    private void execute(Runnable action) {
        try {
            action.run();
        } catch (RuntimeException exception) {
            System.out.println("\nErro: " + friendlyMessage(exception));
        }
        input.waitForEnter();
    }

    private String friendlyMessage(RuntimeException exception) {
        Throwable current = exception;
        while (current.getCause() != null && current.getMessage() == null) {
            current = current.getCause();
        }
        return current.getMessage() == null ? "Nao foi possivel concluir a operacao." : current.getMessage();
    }

    private void printMenu() {
        System.out.println("\n--- " + title + " ---\n");
        for (int index = 0; index < options.size(); index++) {
            System.out.printf("%d - %s%n", index + 1, options.get(index).label());
        }
        System.out.println("0 - Voltar");
    }

    private record MenuOption(String label, Runnable action) {
    }
}
