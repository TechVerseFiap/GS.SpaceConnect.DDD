package com.spacemining.console.input;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Arrays;
import java.util.Scanner;

public class ConsoleInputReader {
    private final Scanner scanner;

    public ConsoleInputReader(Scanner scanner) {
        this.scanner = scanner;
    }

    public String readText(String label) {
        System.out.print(label + ": ");
        return scanner.nextLine().trim();
    }

    public String readRequiredText(String label) {
        while (true) {
            String value = readText(label);
            if (!value.isBlank()) {
                return value;
            }
            System.out.println("O campo e obrigatorio.");
        }
    }

    public int readInt(String label) {
        while (true) {
            try {
                return Integer.parseInt(readRequiredText(label));
            } catch (NumberFormatException exception) {
                System.out.println("Digite um numero inteiro valido.");
            }
        }
    }

    public double readDouble(String label) {
        while (true) {
            try {
                return Double.parseDouble(readRequiredText(label).replace(',', '.'));
            } catch (NumberFormatException exception) {
                System.out.println("Digite um numero valido.");
            }
        }
    }

    public BigDecimal readBigDecimal(String label) {
        while (true) {
            try {
                return new BigDecimal(readRequiredText(label).replace(',', '.'));
            } catch (NumberFormatException exception) {
                System.out.println("Digite um valor decimal valido.");
            }
        }
    }

    public LocalDate readDate(String label) {
        while (true) {
            try {
                return LocalDate.parse(readRequiredText(label + " (AAAA-MM-DD)"));
            } catch (DateTimeParseException exception) {
                System.out.println("Digite uma data no formato AAAA-MM-DD.");
            }
        }
    }

    public <E extends Enum<E>> E readEnum(String label, Class<E> enumType) {
        String values = Arrays.toString(enumType.getEnumConstants());
        while (true) {
            String value = readRequiredText(label + " " + values);
            try {
                return Enum.valueOf(enumType, value.toUpperCase());
            } catch (IllegalArgumentException exception) {
                System.out.println("Opcao invalida. Valores aceitos: " + values);
            }
        }
    }

    public void waitForEnter() {
        System.out.print("\nPressione ENTER para continuar...");
        scanner.nextLine();
    }
}
