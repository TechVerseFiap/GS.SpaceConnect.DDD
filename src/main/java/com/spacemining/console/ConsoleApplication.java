package com.spacemining.console;

import com.spacemining.console.input.ConsoleInputReader;
import com.spacemining.console.menu.ConsoleMenu;

import java.util.List;

public class ConsoleApplication {
    private final ConsoleInputReader input;
    private final List<ConsoleMenu> menus;
    private final List<String> labels;

    public ConsoleApplication(ConsoleInputReader input, List<ConsoleMenu> menus, List<String> labels) {
        this.input = input;
        this.menus = List.copyOf(menus);
        this.labels = List.copyOf(labels);
    }

    public void run() {
        int selected;
        do {
            printMainMenu();
            selected = input.readInt("Opcao");
            if (selected > 0 && selected <= menus.size()) {
                menus.get(selected - 1).run();
            } else if (selected != 0) {
                System.out.println("Opcao invalida.");
            }
        } while (selected != 0);
        System.out.println("\nSpace Mining Monitor encerrado.");
    }

    private void printMainMenu() {
        System.out.println("""

                ===============================
                 SPACE MINING MONITOR
                ===============================
                """);
        for (int index = 0; index < labels.size(); index++) {
            System.out.printf("%d - %s%n", index + 1, labels.get(index));
        }
        System.out.println("0 - Sair");
    }
}
