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
The application supports the following functions:

- SUM
- AVERAGE
- MIN
- MAX

### 5. Ranges and Advanced Functionality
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
- GitHub

## Project Structure

```text
src/
└── main/
    ├── expression/
    ├── model/
    ├── persistence/
    ├── ui/
    └── Main.java

test/
└── main/
    ├── expression/
    └── model/
