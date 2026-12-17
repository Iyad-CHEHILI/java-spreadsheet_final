# The Spreadsheet Final

## Overview

The Spreadsheet Final is a Java-based spreadsheet application developed as part of the Software Architecture course.

The application provides a console interface to create and manage spreadsheets, edit cell contents, evaluate formulas, and save or load spreadsheet files.

## Features

### 1. Spreadsheet Management
- Create a new spreadsheet.
- Set and modify cell contents.
- Retrieve cell contents and calculated values.
- Display spreadsheet data in table format.
- Save and load spreadsheets using the S2V file format.

### 2. Cell Content Types
- Numeric content.
- Text content.
- Formula content.

### 3. Expression Evaluation
- Composite Design Pattern for expression trees.
- Addition, subtraction, multiplication, and division.
- Operator precedence.
- Parentheses support.
- Cell references such as A1 and B2.
- Formula parsing using the Shunting Yard algorithm.

### 4. Spreadsheet Functions
- SUM
- AVERAGE
- MIN
- MAX

### 5. Advanced Functionality
- Cell ranges such as A1:A5 and A1:B3.
- Multiple function arguments.
- Nested functions.
- Formula dependencies.
- Dynamic formula recalculation.
- Circular-reference detection.
- Invalid formula handling.
- Division-by-zero detection.

## Technologies Used

- Java
- IntelliJ IDEA
- JUnit 5
- Git and GitHub

## Project Structure

```text
src/
└── main/
    ├── expression/
    │   ├── BinaryExpression.java
    │   ├── CellReferenceExpression.java
    │   ├── EvaluationContext.java
    │   ├── Expression.java
    │   ├── ExpressionDemo.java
    │   ├── FormulaParser.java
    │   ├── FunctionExpression.java
    │   ├── NumberExpression.java
    │   ├── Operation.java
    │   └── RangeExpression.java
    ├── model/
    │   ├── Cell.java
    │   ├── CellAddress.java
    │   ├── CellContent.java
    │   ├── FormulaContent.java
    │   ├── NumericContent.java
    │   ├── Spreadsheet.java
    │   └── TextContent.java
    ├── persistence/
    │   └── S2VStorage.java
    ├── ui/
    │   └── ConsoleUI.java
    └── Main.java

test/
└── main/
    ├── expression/
    └── model/
```

## How to Run

1. Clone or download the repository.
2. Open the project in IntelliJ IDEA.
3. Configure the JUnit 5 library.
4. Open Main.java.
5. Run the main() method.
6. Use the console menu to interact with the spreadsheet.

## Console Menu

```text
========== SPREADSHEET ==========
1. Create new spreadsheet
2. Set cell content
3. View cell content
4. Load spreadsheet
5. Save spreadsheet
6. Display spreadsheet table
0. Exit
=================================
```

## Example Formulas

```text
=A1+B1*2
=SUM(A1:A5)
=AVERAGE(A1:A5)
=MIN(A1:A5)
=MAX(A1:A5)
=SUM(A1:A3,10,B1)
```

## Testing

The project includes JUnit 5 tests covering:

- Expression trees and arithmetic operations.
- Formula parsing.
- Operator precedence and parentheses.
- Cell references.
- Spreadsheet operations.
- Spreadsheet functions and ranges.
- Nested functions.
- Circular-reference detection.
- Formula dependencies and recalculation.
- Invalid formulas and error handling.

### Test Results

46 tests passed, 0 failures.

## Author

Iyad Chehili

## Course

Software Architecture
