
package main.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SpreadsheetRecalculationTest {

    // Test recalculation after changing a numeric cell
    @Test
    void testRecalculationAfterCellUpdate() {

        Spreadsheet spreadsheet = new Spreadsheet();

        spreadsheet.setCellContent(
                new CellAddress("A", 1),
                new NumericContent("10")
        );

        spreadsheet.setCellContent(
                new CellAddress("B", 1),
                new FormulaContent("=A1*2")
        );

        spreadsheet.setCellContent(
                new CellAddress("C", 1),
                new FormulaContent("=B1+5")
        );

        // Initial calculation
        assertEquals(
                25.0,
                (Double) spreadsheet.getCellValue(
                        new CellAddress("C", 1)
                ),
                0.0001
        );

        // Change A1
        spreadsheet.setCellContent(
                new CellAddress("A", 1),
                new NumericContent("20")
        );

        // C1 should now be 45
        assertEquals(
                45.0,
                (Double) spreadsheet.getCellValue(
                        new CellAddress("C", 1)
                ),
                0.0001
        );
    }

    // Test recalculation after changing a formula
    @Test
    void testFormulaUpdate() {

        Spreadsheet spreadsheet = new Spreadsheet();

        spreadsheet.setCellContent(
                new CellAddress("A", 1),
                new NumericContent("10")
        );

        spreadsheet.setCellContent(
                new CellAddress("B", 1),
                new FormulaContent("=A1+5")
        );

        assertEquals(
                15.0,
                (Double) spreadsheet.getCellValue(
                        new CellAddress("B", 1)
                ),
                0.0001
        );

        // Replace the formula
        spreadsheet.setCellContent(
                new CellAddress("B", 1),
                new FormulaContent("=A1*3")
        );

        assertEquals(
                30.0,
                (Double) spreadsheet.getCellValue(
                        new CellAddress("B", 1)
                ),
                0.0001
        );
    }

    // Test replacing a formula with a numeric value
    @Test
    void testReplaceFormulaWithNumber() {

        Spreadsheet spreadsheet = new Spreadsheet();

        spreadsheet.setCellContent(
                new CellAddress("A", 1),
                new NumericContent("10")
        );

        spreadsheet.setCellContent(
                new CellAddress("B", 1),
                new FormulaContent("=A1*2")
        );

        assertEquals(
                20.0,
                (Double) spreadsheet.getCellValue(
                        new CellAddress("B", 1)
                ),
                0.0001
        );

        // Replace B1 formula with a number
        spreadsheet.setCellContent(
                new CellAddress("B", 1),
                new NumericContent("100")
        );

        assertEquals(
                100.0,
                (Double) spreadsheet.getCellValue(
                        new CellAddress("B", 1)
                ),
                0.0001
        );
    }

    // Test recalculation through multiple dependencies
    @Test
    void testMultipleDependencies() {

        Spreadsheet spreadsheet = new Spreadsheet();

        spreadsheet.setCellContent(
                new CellAddress("A", 1),
                new NumericContent("5")
        );

        spreadsheet.setCellContent(
                new CellAddress("B", 1),
                new FormulaContent("=A1+5")
        );

        spreadsheet.setCellContent(
                new CellAddress("C", 1),
                new FormulaContent("=B1*2")
        );

        spreadsheet.setCellContent(
                new CellAddress("D", 1),
                new FormulaContent("=C1+10")
        );

        assertEquals(
                30.0,
                (Double) spreadsheet.getCellValue(
                        new CellAddress("D", 1)
                ),
                0.0001
        );

        // Update the original cell
        spreadsheet.setCellContent(
                new CellAddress("A", 1),
                new NumericContent("10")
        );

        assertEquals(
                40.0,
                (Double) spreadsheet.getCellValue(
                        new CellAddress("D", 1)
                ),
                0.0001
        );
    }
}
