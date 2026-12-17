
package main.ui;

import main.model.*;
import main.persistence.S2VStorage;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Map;
import java.util.Scanner;

public class ConsoleUI {

    private Spreadsheet spreadsheet;
    private final S2VStorage storage;
    private final Scanner scanner;

    public ConsoleUI() {
        spreadsheet = new Spreadsheet();
        storage = new S2VStorage();
        scanner = new Scanner(System.in);
    }

    public void start() {
        boolean running = true;

        while (running) {
            showMenu();
            String option = scanner.nextLine().trim();

            try {
                switch (option) {
                    case "1" -> newSpreadsheet();
                    case "2" -> setCellContent();
                    case "3" -> viewCellContent();
                    case "4" -> loadSpreadsheet();
                    case "5" -> saveSpreadsheet();
                    case "6" -> displaySpreadsheet();
                    case "0" -> running = false;
                    default -> System.out.println("Invalid option.");
                }

            } catch (IllegalArgumentException e) {
                System.out.println("Invalid input: " + e.getMessage());

            } catch (IOException e) {
                System.out.println("File error: " + e.getMessage());
            }
        }

        System.out.println("Goodbye!");
    }

    private void showMenu() {
        System.out.println("\n========== SPREADSHEET ==========");
        System.out.println("1. Create new spreadsheet");
        System.out.println("2. Set cell content");
        System.out.println("3. View cell content");
        System.out.println("4. Load spreadsheet");
        System.out.println("5. Save spreadsheet");
        System.out.println("6. Display spreadsheet table");
        System.out.println("0. Exit");
        System.out.println("=================================");
        System.out.print("Choose an option: ");
    }

    private void newSpreadsheet() {
        spreadsheet = new Spreadsheet();
        System.out.println("New spreadsheet created.");
    }

    private void setCellContent() {
        System.out.print("Cell column (A, B, AA...): ");
        String column = scanner.nextLine().trim();

        System.out.print("Cell row (1, 2, 3...): ");
        int row = Integer.parseInt(scanner.nextLine().trim());

        System.out.print("Enter cell content: ");
        String content = scanner.nextLine();

        CellAddress address = new CellAddress(column, row);
        CellContent cellContent;

        if (content.startsWith("=")) {
            cellContent = new FormulaContent(content);

        } else if (content.isEmpty()) {
            cellContent = new TextContent("");

        } else {
            try {
                Double.parseDouble(content);
                cellContent = new NumericContent(content);

            } catch (NumberFormatException e) {
                cellContent = new TextContent(content);
            }
        }

        spreadsheet.setCellContent(address, cellContent);

        System.out.println(address + " updated successfully.");
    }

    private void viewCellContent() {
        System.out.print("Cell column: ");
        String column = scanner.nextLine().trim();

        System.out.print("Cell row: ");
        int row = Integer.parseInt(scanner.nextLine().trim());

        CellAddress address = new CellAddress(column, row);

        String content = spreadsheet.getCellContent(address).getContent();

        System.out.println(address + " content: " + content);

        try {
            Object value = spreadsheet.getCellValue(address);
            System.out.println("Calculated value: " + value);

        } catch (RuntimeException e) {
            System.out.println("Calculated value: #ERROR");
            System.out.println("Reason: " + e.getMessage());
        }
    }

    // Display all stored cells in table form
    private void displaySpreadsheet() {

        Map<CellAddress, Cell> cells = spreadsheet.getCells();

        if (cells.isEmpty()) {
            System.out.println("The spreadsheet is empty.");
            return;
        }

        int minRow = Integer.MAX_VALUE;
        int maxRow = 0;

        int minColumn = Integer.MAX_VALUE;
        int maxColumn = 0;

        // Find the spreadsheet boundaries
        for (CellAddress address : cells.keySet()) {

            int row = address.getRow();
            int column = columnToNumber(address.getColumn());

            minRow = Math.min(minRow, row);
            maxRow = Math.max(maxRow, row);

            minColumn = Math.min(minColumn, column);
            maxColumn = Math.max(maxColumn, column);
        }

        System.out.println("\n========== SPREADSHEET TABLE ==========");

        // Display column headers
        System.out.printf("%10s", "Row");

        for (int column = minColumn; column <= maxColumn; column++) {
            System.out.printf("%10s", numberToColumn(column));
        }

        System.out.println();

        // Display cell values
        for (int row = minRow; row <= maxRow; row++) {

            System.out.printf("%10d", row);

            for (int column = minColumn;
                 column <= maxColumn;
                 column++) {

                CellAddress address = new CellAddress(
                        numberToColumn(column),
                        row
                );

                String value = "";

                try {
                    Object cellValue = spreadsheet.getCellValue(address);

                    if (cellValue != null) {
                        value = String.valueOf(cellValue);
                    }

                } catch (RuntimeException e) {
                    value = "#ERROR";
                }

                System.out.printf("%10s", value);
            }

            System.out.println();
        }

        System.out.println("=======================================");
    }

    // Convert column letters to a number: A=1, B=2, AA=27
    private int columnToNumber(String column) {

        int result = 0;

        for (int i = 0; i < column.length(); i++) {
            result = result * 26
                    + (column.charAt(i) - 'A' + 1);
        }

        return result;
    }

    // Convert a number to column letters: 1=A, 2=B, 27=AA
    private String numberToColumn(int number) {

        StringBuilder column = new StringBuilder();

        while (number > 0) {

            int remainder = (number - 1) % 26;

            column.insert(0, (char) ('A' + remainder));

            number = (number - 1) / 26;
        }

        return column.toString();
    }

    private void loadSpreadsheet() throws IOException {
        System.out.print("Enter file path: ");
        Path path = Path.of(scanner.nextLine().trim());

        spreadsheet = storage.load(path);

        System.out.println("Spreadsheet loaded successfully.");
    }

    private void saveSpreadsheet() throws IOException {
        System.out.print("Enter file path: ");
        Path path = Path.of(scanner.nextLine().trim());

        storage.save(spreadsheet, path);

        System.out.println("Spreadsheet saved successfully.");
    }
}
