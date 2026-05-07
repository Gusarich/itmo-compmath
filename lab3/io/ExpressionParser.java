package io;

import java.util.Locale;
import java.util.function.DoubleUnaryOperator;

public final class ExpressionParser {
    public static DoubleUnaryOperator parse(String expression, String label) {
        String source = expression == null ? "" : expression.trim();
        if (source.isEmpty()) {
            throw new IllegalArgumentException("Не заполнено поле \"" + label + "\".");
        }
        Parser parser = new Parser(source, label);
        DoubleUnaryOperator operator = parser.parseExpression();
        parser.ensureFinished();
        return x -> {
            double value = operator.applyAsDouble(x);
            InputUtils.ensureFinite(value, label + "(x)");
            return value;
        };
    }

    private ExpressionParser() {
    }

    private static final class Parser {
        private final String source;
        private final String label;
        private int index;

        Parser(String source, String label) {
            this.source = source;
            this.label = label;
        }

        DoubleUnaryOperator parseExpression() {
            DoubleUnaryOperator result = parseTerm();
            while (true) {
                skipWhitespace();
                if (match('+')) {
                    DoubleUnaryOperator right = parseTerm();
                    DoubleUnaryOperator left = result;
                    result = x -> left.applyAsDouble(x) + right.applyAsDouble(x);
                } else if (match('-')) {
                    DoubleUnaryOperator right = parseTerm();
                    DoubleUnaryOperator left = result;
                    result = x -> left.applyAsDouble(x) - right.applyAsDouble(x);
                } else {
                    return result;
                }
            }
        }

        private DoubleUnaryOperator parseTerm() {
            DoubleUnaryOperator result = parseUnary();
            while (true) {
                skipWhitespace();
                if (match('*')) {
                    DoubleUnaryOperator right = parseUnary();
                    DoubleUnaryOperator left = result;
                    result = x -> left.applyAsDouble(x) * right.applyAsDouble(x);
                } else if (match('/')) {
                    DoubleUnaryOperator right = parseUnary();
                    DoubleUnaryOperator left = result;
                    result = x -> left.applyAsDouble(x) / right.applyAsDouble(x);
                } else {
                    return result;
                }
            }
        }

        private DoubleUnaryOperator parsePower() {
            DoubleUnaryOperator base = parsePrimary();
            skipWhitespace();
            if (!match('^')) {
                return base;
            }
            DoubleUnaryOperator exponent = parseUnary();
            return x -> Math.pow(base.applyAsDouble(x), exponent.applyAsDouble(x));
        }

        private DoubleUnaryOperator parseUnary() {
            skipWhitespace();
            if (match('+')) {
                return parseUnary();
            }
            if (match('-')) {
                DoubleUnaryOperator operand = parseUnary();
                return x -> -operand.applyAsDouble(x);
            }
            return parsePower();
        }

        private DoubleUnaryOperator parsePrimary() {
            skipWhitespace();
            if (match('(')) {
                DoubleUnaryOperator nested = parseExpression();
                expect(')');
                return nested;
            }

            if (peekDigit() || peek('.')) {
                return parseNumber();
            }

            if (peekLetter()) {
                String identifier = parseIdentifier();
                String normalized = identifier.toLowerCase(Locale.ROOT);
                if ("x".equals(normalized)) {
                    return x -> x;
                }
                if ("pi".equals(normalized)) {
                    return x -> Math.PI;
                }
                if ("e".equals(normalized)) {
                    return x -> Math.E;
                }
                skipWhitespace();
                if (!match('(')) {
                    throw error("После идентификатора \"" + identifier + "\" ожидалась открывающая скобка.");
                }
                DoubleUnaryOperator argument = parseExpression();
                expect(')');
                return buildFunction(normalized, argument);
            }

            throw error("Неожиданный символ \"" + currentFragment() + "\".");
        }

        private DoubleUnaryOperator parseNumber() {
            int start = index;
            boolean hasExponent = false;
            while (index < source.length()) {
                char ch = source.charAt(index);
                if (Character.isDigit(ch) || ch == '.') {
                    index++;
                    continue;
                }
                if ((ch == 'e' || ch == 'E') && !hasExponent) {
                    hasExponent = true;
                    index++;
                    if (index < source.length() && (source.charAt(index) == '+' || source.charAt(index) == '-')) {
                        index++;
                    }
                    continue;
                }
                break;
            }
            String token = source.substring(start, index);
            double value = InputUtils.parseDoubleToken(token, label);
            return x -> value;
        }

        private String parseIdentifier() {
            int start = index;
            while (index < source.length()) {
                char ch = source.charAt(index);
                if (Character.isLetter(ch) || Character.isDigit(ch) || ch == '_') {
                    index++;
                } else {
                    break;
                }
            }
            return source.substring(start, index);
        }

        private DoubleUnaryOperator buildFunction(String name, DoubleUnaryOperator argument) {
            return switch (name) {
                case "sin" -> x -> Math.sin(argument.applyAsDouble(x));
                case "cos" -> x -> Math.cos(argument.applyAsDouble(x));
                case "tan", "tg" -> x -> Math.tan(argument.applyAsDouble(x));
                case "asin", "arcsin" -> x -> Math.asin(argument.applyAsDouble(x));
                case "acos", "arccos" -> x -> Math.acos(argument.applyAsDouble(x));
                case "atan", "arctan", "arctg" -> x -> Math.atan(argument.applyAsDouble(x));
                case "sqrt" -> x -> Math.sqrt(argument.applyAsDouble(x));
                case "abs" -> x -> Math.abs(argument.applyAsDouble(x));
                case "ln" -> x -> Math.log(argument.applyAsDouble(x));
                case "log" -> x -> Math.log10(argument.applyAsDouble(x));
                case "exp" -> x -> Math.exp(argument.applyAsDouble(x));
                case "floor" -> x -> Math.floor(argument.applyAsDouble(x));
                case "ceil" -> x -> Math.ceil(argument.applyAsDouble(x));
                default -> throw error(
                        "Неизвестная функция \"" + name + "\". Поддерживаются sin, cos, tan, asin, acos, atan, sqrt, abs, ln, log, exp, floor, ceil.");
            };
        }

        void ensureFinished() {
            skipWhitespace();
            if (index != source.length()) {
                throw error("Лишний фрагмент в конце выражения: \"" + source.substring(index).trim() + "\".");
            }
        }

        private void expect(char expected) {
            skipWhitespace();
            if (!match(expected)) {
                throw error("Ожидался символ \"" + expected + "\".");
            }
        }

        private boolean match(char expected) {
            if (index < source.length() && source.charAt(index) == expected) {
                index++;
                return true;
            }
            return false;
        }

        private boolean peek(char expected) {
            return index < source.length() && source.charAt(index) == expected;
        }

        private boolean peekDigit() {
            return index < source.length() && Character.isDigit(source.charAt(index));
        }

        private boolean peekLetter() {
            return index < source.length() && Character.isLetter(source.charAt(index));
        }

        private void skipWhitespace() {
            while (index < source.length() && Character.isWhitespace(source.charAt(index))) {
                index++;
            }
        }

        private String currentFragment() {
            if (index >= source.length()) {
                return "конец строки";
            }
            return Character.toString(source.charAt(index));
        }

        private IllegalArgumentException error(String details) {
            return new IllegalArgumentException(
                    "Некорректное выражение в поле \"" + label + "\" около позиции " + (index + 1) + ": " + details);
        }
    }
}
