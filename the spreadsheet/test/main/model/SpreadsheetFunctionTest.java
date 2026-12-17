
package main.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SpreadsheetFunctionTest {

    // Prepare a spreadsheet containing values from A1 to A5
    private Spreadsheet createTestSpreadsheet() {

        Spreadsheet spreadsheet = new Spreadsheet();

        spreadsheet.setCellContent(
                new CellAddress("A", 1),
                new NumericContent("10")
        );

        spreadsheet.setCellContent(
                new CellAddress("A", 2),
                new NumericContent("20")
        );

        spreadsheet.setCellContent(
                new CellAddress("A", 3),
                new NumericContent("30")
        );

        spreadsheet.setCellContent(
                new CellAddress("A", 4),
                new NumericContent("40")
        );

        spreadsheet.setCellContent(
                new CellAddress("A", 5),
                new NumericContent("50")
        );

        return spreadsheet;
    }

    // Test SUM
    @Test
    void testSumFunction() {

        Spreadsheet spreadsheet = createTestSpreadsheet();

        spreadsheet.setCellContent(
                new CellAddress("B", 1),
                new FormulaContent("=SUM(A1:A5)")
        );

        assertEquals(
                150.0,
                (Double) spreadsheet.getCellValue(
                        new CellAddress("B", 1)
                ),
                0.0001
        );
    }

    // Test AVERAGE
    @Test
    void testAverageFunction() {

        Spreadsheet spreadsheet = createTestSpreadsheet();

        spreadsheet.setCellContent(
                new CellAddress("B", 1),
                new FormulaContent("=AVERAGE(A1:A5)")
        );

        assertEquals(
                30.0,
                (Double) spreadsheet.getCellValue(
                        new CellAddress("B", 1)
                ),
                0.0001
        );
    }

    // Test MIN
    @Test
    void testMinFunction() {

        Spreadsheet spreadsheet = createTestSpreadsheet();

        spreadsheet.setCellContent(
                new CellAddress("B", 1),
                new FormulaContent("=MIN(A1:A5)")
        );

        assertEquals(
                10.0,
                (Double) spreadsheet.getCellValue(
                        new CellAddress("B", 1)
                ),
                0.0001
        );
    }

    // Test MAX
    @Test
    void testMaxFunction() {

        Spreadsheet spreadsheet = createTestSpreadsheet();

        spreadsheet.setCellContent(
                new CellAddress("B", 1),
                new FormulaContent("=MAX(A1:A5)")
        );

        assertEquals(
                50.0,
                (Double) spreadsheet.getCellValue(
                        new CellAddress("B", 1)
                ),
                0.0001
        );
    }

    // Test SUM with multiple arguments
    @Test
    void testSumWithMultipleArguments() {

        Spreadsheet spreadsheet = createTestSpreadsheet();

        spreadsheet.setCellContent(
                new CellAddress("B", 1),
                new FormulaContent("=SUM(A1:A3,10,A5)")
        );

        assertEquals(
                120.0,
                (Double) spreadsheet.getCellValue(
                        new CellAddress("B", 1)
                ),
                0.0001
        );
    }

    // Test SUM with a two-dimensional range
    @Test
    void testFunctionWithTwoDimensionalRange() {

        Spreadsheet spreadsheet = new Spreadsheet();

        spreadsheet.setCellContent(
                new CellAddress("A", 1),
                new NumericContent("10")
        );

        spreadsheet.setCellContent(
                new CellAddress("B", 1),
                new NumericContent("20")
        );

        spreadsheet.setCellContent(
                new CellAddress("A", 2),
                new NumericContent("30")
        );

        spreadsheet.setCellContent(
                new CellAddress("B", 2),
                new NumericContent("40")
        );

        spreadsheet.setCellContent(
                new CellAddress("C", 1),
                new FormulaContent("=SUM(A1:B2)")
        );

        assertEquals(
                100.0,
                (Double) spreadsheet.getCellValue(
                        new CellAddress("C", 1)
                ),
                0.0001
        );
    }
}
