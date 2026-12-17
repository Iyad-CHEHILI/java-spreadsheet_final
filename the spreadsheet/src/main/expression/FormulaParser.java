
package main.expression;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Locale;

public class FormulaParser {

    private static final List<String> SUPPORTED_FUNCTIONS =
            List.of("SUM", "AVERAGE", "MIN", "MAX");

    // Parse a formula and build its expression tree
    public static Expression parse(String formula) {

        if (formula == null || formula.isBlank()) {
            throw new IllegalArgumentException(
                    "Formula cannot be empty"
            );
        }

        formula = formula.trim();

        if (formula.startsWith("=")) {
            formula = formula.substring(1).trim();
        }

        List<String> tokens = tokenize(formula);
        List<String> postfix = toPostfix(tokens);

        return buildExpressionTree(postfix);
    }

    // Tokenize numbers, references, ranges, functions and operators
    private static List<String> tokenize(String formula) {

        List<String> tokens = new ArrayList<>();

        int i = 0;
        boolean expectOperand = true;

        while (i < formula.length()) {

            char c = formula.charAt(i);

            if (Character.isWhitespace(c)) {
                i++;
                continue;
            }

            // Numbers
            if (Character.isDigit(c) ||
                    (c == '.' && i + 1 < formula.length()
                            && Character.isDigit(formula.charAt(i + 1)))) {

                if (!expectOperand) {
                    throw new IllegalArgumentException(
                            "Missing operator before number"
                    );
                }

                int start = i;
                boolean decimalPoint = false;

                while (i < formula.length()) {

                    char current = formula.charAt(i);

                    if (Character.isDigit(current)) {
                        i++;
                    } else if (current == '.' && !decimalPoint) {
                        decimalPoint = true;
                        i++;
                    } else {
                        break;
                    }
                }

                String number = formula.substring(start, i);

                try {
                    Double.parseDouble(number);
                } catch (NumberFormatException e) {
                    throw new IllegalArgumentException(
                            "Invalid number: " + number
                    );
                }

                tokens.add(number);
                expectOperand = false;
                continue;
            }

            // Cell references and function names
            if (Character.isLetter(c)) {

                if (!expectOperand) {
                    throw new IllegalArgumentException(
                            "Missing operator"
                    );
                }

                int start = i;

                while (i < formula.length()
                        && Character.isLetter(formula.charAt(i))) {
                    i++;
                }

                String letters = formula.substring(start, i);

                int digitStart = i;

                while (i < formula.length()
                        && Character.isDigit(formula.charAt(i))) {
                    i++;
                }

                String digits = formula.substring(digitStart, i);

                // Function name, for example SUM(
                if (digits.isEmpty()) {

                    int next = i;

                    while (next < formula.length()
                            && Character.isWhitespace(
                            formula.charAt(next))) {
                        next++;
                    }

                    if (next >= formula.length()
                            || formula.charAt(next) != '(') {
                        throw new IllegalArgumentException(
                                "Invalid cell reference or function: "
                                        + letters
                        );
                    }

                    String function =
                            letters.toUpperCase(Locale.ROOT);

                    if (!SUPPORTED_FUNCTIONS.contains(function)) {
                        throw new IllegalArgumentException(
                                "Unsupported function: " + function
                        );
                    }

                    tokens.add("FUNC:" + function);
                    continue;
                }

                String reference = letters + digits;

                if (!reference.matches("[a-zA-Z]+[1-9][0-9]*")) {
                    throw new IllegalArgumentException(
                            "Invalid cell reference: " + reference
                    );
                }

                // Check whether this reference begins a range
                int next = i;

                while (next < formula.length()
                        && Character.isWhitespace(formula.charAt(next))) {
                    next++;
                }

                if (next < formula.length()
                        && formula.charAt(next) == ':') {

                    i = next + 1;

                    while (i < formula.length()
                            && Character.isWhitespace(formula.charAt(i))) {
                        i++;
                    }

                    int endStart = i;

                    while (i < formula.length()
                            && Character.isLetter(formula.charAt(i))) {
                        i++;
                    }

                    int endDigitStart = i;

                    while (i < formula.length()
                            && Character.isDigit(formula.charAt(i))) {
                        i++;
                    }

                    String endReference =
                            formula.substring(endStart, i);

                    if (!endReference.matches(
                            "[a-zA-Z]+[1-9][0-9]*")) {
                        throw new IllegalArgumentException(
                                "Invalid range"
                        );
                    }

                    tokens.add(
                            "RANGE:" + reference.toUpperCase(Locale.ROOT)
                                    + ":" + endReference.toUpperCase(
                                    Locale.ROOT
                            )
                    );

                } else {
                    tokens.add(
                            reference.toUpperCase(Locale.ROOT)
                    );
                }

                expectOperand = false;
                continue;
            }

            // Opening parenthesis
            if (c == '(') {

                if (!expectOperand) {
                    throw new IllegalArgumentException(
                            "Missing operator before '('"
                    );
                }

                tokens.add("(");
                i++;
                continue;
            }

            // Closing parenthesis
            if (c == ')') {

                if (expectOperand) {
                    throw new IllegalArgumentException(
                            "Unexpected ')'"
                    );
                }

                tokens.add(")");
                expectOperand = false;
                i++;
                continue;
            }

            // Function argument separator
            if (c == ',') {

                if (expectOperand) {
                    throw new IllegalArgumentException(
                            "Empty function argument"
                    );
                }

                tokens.add(",");
                expectOperand = true;
                i++;
                continue;
            }

            // Arithmetic operators
            if (c == '+' || c == '-' || c == '*'
                    || c == '/') {

                String operator;

                if (expectOperand) {

                    if (c == '+' || c == '-') {
                        operator = "u" + c;
                    } else {
                        throw new IllegalArgumentException(
                                "Unexpected operator: " + c
                        );
                    }

                } else {
                    operator = String.valueOf(c);
                    expectOperand = true;
                }

                tokens.add(operator);
                i++;
                continue;
            }

            throw new IllegalArgumentException(
                    "Invalid character: " + c
            );
        }

        if (expectOperand) {
            throw new IllegalArgumentException(
                    "Incomplete formula"
            );
        }

        return tokens;
    }

    // Shunting Yard algorithm
    private static List<String> toPostfix(List<String> tokens) {

        List<String> output = new ArrayList<>();

        Deque<String> operators = new ArrayDeque<>();
        Deque<Boolean> functionParentheses = new ArrayDeque<>();
        Deque<FunctionFrame> functionFrames = new ArrayDeque<>();

        for (String token : tokens) {

            if (isNumber(token)
                    || isCellReference(token)
                    || isRange(token)) {

                output.add(token);
            }

            // Function name
            else if (token.startsWith("FUNC:")) {
                operators.push(token);
            }

            // Opening parenthesis

            else if (token.equals("(")) {

                boolean isFunction =
                        !operators.isEmpty()
                                && operators.peek().startsWith("FUNC:");

                // Get the function name before pushing "("
                String functionToken = isFunction
                        ? operators.peek()
                        : null;

                operators.push("(");
                functionParentheses.push(isFunction);

                if (isFunction) {
                    String name = functionToken.substring(5);

                    functionFrames.push(
                            new FunctionFrame(name)
                    );
                }
            }


            // Comma between function arguments
            else if (token.equals(",")) {

                if (functionParentheses.isEmpty()
                        || !functionParentheses.peek()) {
                    throw new IllegalArgumentException(
                            "Comma must separate function arguments"
                    );
                }

                while (!operators.isEmpty()
                        && !operators.peek().equals("(")) {
                    output.add(operators.pop());
                }

                if (operators.isEmpty()) {
                    throw new IllegalArgumentException(
                            "Invalid function arguments"
                    );
                }

                functionFrames.peek().commas++;
            }

            // Closing parenthesis
            else if (token.equals(")")) {

                while (!operators.isEmpty()
                        && !operators.peek().equals("(")) {
                    output.add(operators.pop());
                }

                if (operators.isEmpty()) {
                    throw new IllegalArgumentException(
                            "Mismatched parentheses"
                    );
                }

                operators.pop();

                boolean isFunction = functionParentheses.pop();

                if (isFunction) {

                    FunctionFrame frame = functionFrames.pop();

                    if (operators.isEmpty()
                            || !operators.peek().startsWith("FUNC:")) {
                        throw new IllegalArgumentException(
                                "Invalid function call"
                        );
                    }

                    operators.pop();

                    int argumentCount = frame.commas + 1;

                    output.add(
                            "CALL:" + frame.name + ":" + argumentCount
                    );
                }

                // Apply unary operators after parentheses
                if (!operators.isEmpty()
                        && isUnary(operators.peek())) {
                    output.add(operators.pop());
                }
            }

            // Arithmetic operators
            else if (isOperator(token)) {

                while (!operators.isEmpty()
                        && isOperator(operators.peek())
                        && shouldPop(operators.peek(), token)) {
                    output.add(operators.pop());
                }

                operators.push(token);
            }
        }

        while (!operators.isEmpty()) {

            String operator = operators.pop();

            if (operator.equals("(")
                    || operator.startsWith("FUNC:")) {
                throw new IllegalArgumentException(
                        "Mismatched parentheses"
                );
            }

            output.add(operator);
        }

        if (!functionParentheses.isEmpty()
                || !functionFrames.isEmpty()) {
            throw new IllegalArgumentException(
                    "Invalid function expression"
            );
        }

        return output;
    }

    // Function information during parsing
    private static class FunctionFrame {

        private final String name;
        private int commas;

        private FunctionFrame(String name) {
            this.name = name;
            this.commas = 0;
        }
    }

    // Operator precedence
    private static int precedence(String operator) {

        if (isUnary(operator)) {
            return 3;
        }

        if (operator.equals("*") || operator.equals("/")) {
            return 2;
        }

        return 1;
    }

    private static boolean shouldPop(
            String top,
            String current
    ) {

        if (isUnary(current)) {
            return precedence(top) > precedence(current);
        }

        return precedence(top) >= precedence(current);
    }

    // Build the expression tree from postfix notation
    private static Expression buildExpressionTree(
            List<String> postfix
    ) {

        Deque<Object> stack = new ArrayDeque<>();

        for (String token : postfix) {

            if (isNumber(token)) {

                stack.push(
                        new NumberExpression(
                                Double.parseDouble(token)
                        )
                );
            }

            else if (isCellReference(token)) {

                stack.push(
                        new CellReferenceExpression(token)
                );
            }

            else if (isRange(token)) {

                String[] parts = token.split(":");

                if (parts.length != 3) {
                    throw new IllegalArgumentException(
                            "Invalid cell range: " + token
                    );
                }

                stack.push(
                        new RangeExpression(
                                parts[1],
                                parts[2]
                        )
                );
            }

            else if (token.startsWith("CALL:")) {

                String[] parts = token.split(":");

                String functionName = parts[1];
                int argumentCount = Integer.parseInt(parts[2]);

                if (stack.size() < argumentCount) {
                    throw new IllegalArgumentException(
                            "Not enough function arguments"
                    );
                }

                List<Object> allArguments = new ArrayList<>();

                for (int i = 0; i < argumentCount; i++) {
                    allArguments.add(0, stack.pop());
                }

                List<Expression> arguments = new ArrayList<>();
                List<RangeExpression> ranges = new ArrayList<>();

                for (Object argument : allArguments) {

                    if (argument instanceof Expression) {
                        arguments.add((Expression) argument);

                    } else if (argument instanceof RangeExpression) {
                        ranges.add((RangeExpression) argument);

                    } else {
                        throw new IllegalArgumentException(
                                "Invalid function argument"
                        );
                    }
                }

                stack.push(
                        new FunctionExpression(
                                functionName,
                                arguments,
                                ranges
                        )
                );
            }

            else if (isUnary(token)) {

                if (stack.isEmpty()
                        || !(stack.peek() instanceof Expression)) {
                    throw new IllegalArgumentException(
                            "Invalid unary expression"
                    );
                }

                Expression operand = (Expression) stack.pop();

                if (token.equals("u-")) {
                    stack.push(
                            new BinaryExpression(
                                    new NumberExpression(0),
                                    Operation.SUBTRACT,
                                    operand
                            )
                    );
                } else {
                    stack.push(operand);
                }
            }

            else if (isOperator(token)) {

                if (stack.size() < 2) {
                    throw new IllegalArgumentException(
                            "Invalid expression"
                    );
                }

                Object rightObject = stack.pop();
                Object leftObject = stack.pop();

                if (!(leftObject instanceof Expression)
                        || !(rightObject instanceof Expression)) {
                    throw new IllegalArgumentException(
                            "Ranges can only be used as function arguments"
                    );
                }

                Expression right = (Expression) rightObject;
                Expression left = (Expression) leftObject;

                Operation operation;

                switch (token) {
                    case "+":
                        operation = Operation.ADD;
                        break;
                    case "-":
                        operation = Operation.SUBTRACT;
                        break;
                    case "*":
                        operation = Operation.MULTIPLY;
                        break;
                    case "/":
                        operation = Operation.DIVIDE;
                        break;
                    default:
                        throw new IllegalArgumentException(
                                "Unknown operator: " + token
                        );
                }

                stack.push(
                        new BinaryExpression(
                                left,
                                operation,
                                right
                        )
                );
            }
        }

        if (stack.size() != 1
                || !(stack.peek() instanceof Expression)) {
            throw new IllegalArgumentException(
                    "Invalid formula"
            );
        }

        return (Expression) stack.pop();
    }

    private static boolean isNumber(String token) {

        try {
            Double.parseDouble(token);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    private static boolean isCellReference(String token) {
        return token.matches("[A-Z]+[1-9][0-9]*");
    }

    private static boolean isRange(String token) {
        return token.startsWith("RANGE:");
    }

    private static boolean isUnary(String token) {
        return token.equals("u+") || token.equals("u-");
    }

    private static boolean isOperator(String token) {
        return token.equals("+")
                || token.equals("-")
                || token.equals("*")
                || token.equals("/")
                || isUnary(token);
    }
}
