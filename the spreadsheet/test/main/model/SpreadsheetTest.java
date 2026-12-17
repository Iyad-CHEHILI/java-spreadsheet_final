
package main.model;

import main.expression.BinaryExpression;
import main.expression.CellReferenceExpression;
import main.expression.Expression;
import main.expression.NumberExpression;
import main.expression.Operation;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SpreadsheetTest {

    @Test
    void testNumericCellValue() {
        Spreadsheet spreadsheet = new Spreadsheet();

        spreadsheet.setCellContent(
                new CellAddress("A", 1),
                new NumericContent("10")
        );

        assertEquals(
                10.0,
                (Double) spreadsheet.getCellValue(
                        new CellAddress("A", 1)
                ),
                0.0001
        );
    }

    @Test
    void testTextCellValue() {
        Spreadsheet spreadsheet = new Spreadsheet();

        spreadsheet.setCellContent(
                new CellAddress("B", 1),
                new TextContent("Hello")
        );

        assertEquals(
                "Hello",
                spreadsheet.getCellValue(
                        new CellAddress("B", 1)
                )
        );
    }

    @Test
    void testEmptyCellValue() {
        Spreadsheet spreadsheet = new Spreadsheet();

        assertEquals(
                "",
                spreadsheet.getCellValue(
                        new CellAddress("C", 1)
                )
        );
    }

    // Test manual expression tree evaluation
    @Test
    void testFormulaEvaluation() {
        Spreadsheet spreadsheet = new Spreadsheet();

        Expression expression = new BinaryExpression(
                new NumberExpression(1),
                Operation.ADD,
                new BinaryExpression(
                        new NumberExpression(2),
                        Operation.MULTIPLY,
                        new NumberExpression(4)
                )
        );

        spreadsheet.setCellContent(
                new CellAddress("A", 1),
                new FormulaContent("=1+2*4", expression)
        );

        assertEquals(
                9.0,
                (Double) spreadsheet.getCellValue(
                        new CellAddress("A", 1)
                ),
                0.0001
        );
    }

    // Test automatic formula parsing
    @Test
    void testAutomaticFormulaParsing() {
        Spreadsheet spreadsheet = new Spreadsheet();

        spreadsheet.setCellContent(
                new CellAddress("A", 1),
                new FormulaContent("=1+2*4")
        );

        assertEquals(
                9.0,
                (Double) spreadsheet.getCellValue(
                        new CellAddress("A", 1)
                ),
                0.0001
        );
    }

    // Test references between numeric cells
    @Test
    void testCellReferences() {
        Spreadsheet spreadsheet = new Spreadsheet();

        spreadsheet.setCellContent(
                new CellAddress("A", 1),
                new NumericContent("10")
        );

        spreadsheet.setCellContent(
                new CellAddress("B", 1),
                new NumericContent("20")
        );

        Expression expression = new BinaryExpression(
                new CellReferenceExpression("A1"),
                Operation.ADD,
                new CellReferenceExpression("B1")
        );

        spreadsheet.setCellContent(
                new CellAddress("C", 1),
                new FormulaContent("=A1+B1", expression)
        );

        assertEquals(
                30.0,
                (Double) spreadsheet.getCellValue(
                        new CellAddress("C", 1)
                ),
                0.0001
        );
    }

    // Test a formula referencing another formula
    @Test
    void testNestedCellReferences() {
        Spreadsheet spreadsheet = new Spreadsheet();

        spreadsheet.setCellContent(
                new CellAddress("A", 1),
                new NumericContent("10")
        );

        Expression expressionB = new BinaryExpression(
                new CellReferenceExpression("A1"),
                Operation.MULTIPLY,
                new NumberExpression(2)
        );

        spreadsheet.setCellContent(
                new CellAddress("B", 1),
                new FormulaContent("=A1*2", expressionB)
        );

        Expression expressionC = new BinaryExpression(
                new CellReferenceExpression("B1"),
                Operation.ADD,
                new NumberExpression(5)
        );

        spreadsheet.setCellContent(
                new CellAddress("C", 1),
                new FormulaContent("=B1+5", expressionC)
        );

        assertEquals(
                25.0,
                (Double) spreadsheet.getCellValue(
                        new CellAddress("C", 1)
                ),
                0.0001
        );
    }

    // Test circular reference detection
    @Test
    void testCircularReference() {
        Spreadsheet spreadsheet = new Spreadsheet();

        spreadsheet.setCellContent(
                new CellAddress("A", 1),
                new FormulaContent("=B1")
        );

        spreadsheet.setCellContent(
                new CellAddress("B", 1),
                new FormulaContent("=A1")
        );

        assertThrows(
                IllegalStateException.class,
                () -> spreadsheet.getCellValue(
                        new CellAddress("A", 1)
                )
        );
    }

    // Test that text cannot be used in numeric calculations
    @Test
    void testReferenceToTextCell() {
        Spreadsheet spreadsheet = new Spreadsheet();

        spreadsheet.setCellContent(
                new CellAddress("A", 1),
                new TextContent("Hello")
        );

        spreadsheet.setCellContent(
                new CellAddress("B", 1),
                new FormulaContent("=A1+5")
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> spreadsheet.getCellValue(
                        new CellAddress("B", 1)
                )
        );
    }

    // Test automatic formula parsing with cell references
    @Test
    void testAutomaticFormulaWithCellReferences() {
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
                new CellAddress("C", 1),
                new FormulaContent("=A1+B1*2")
        );

        assertEquals(
                50.0,
                (Double) spreadsheet.getCellValue(
                        new CellAddress("C", 1)
                ),
                0.0001
        );
    }
}
