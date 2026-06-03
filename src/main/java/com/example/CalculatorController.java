package com.example;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;

public class CalculatorController {

    @FXML private Button bracket_left;
    @FXML private Button bracket_right;
    @FXML private Button clear;
    @FXML private Button degree;
    @FXML private Button del;
    @FXML private Button devide;
    @FXML private Button dot;
    @FXML private Button equal;
    @FXML private Button minus;
    @FXML private Button plus;
    @FXML private Button root;
    @FXML private Button times;
    @FXML private TextField txt_reslut;

    private boolean isStartNumber = true;

    @FXML
    void enter(ActionEvent event) { onEqualClick(event); }

    @FXML
    void onNumberClick(ActionEvent event) {
        String number = ((Button) event.getSource()).getText();
        String text = txt_reslut.getText();

        if (text.equals("ERROR!!!")) {
            txt_reslut.clear();
            isStartNumber = true;
        }

        if (isStartNumber) {
            txt_reslut.setText(number);
            isStartNumber = false;
        } else {
            if (text.equals("0")) txt_reslut.setText(number);
            else txt_reslut.appendText(number);
        }
    }

    @FXML
    void onOperatorClick(ActionEvent event) {
        String currentText = txt_reslut.getText();
        if (currentText.isEmpty() || currentText.equals("ERROR!!!")) return;

        Button button = (Button) event.getSource();
        String value = button.getText();

        if (value.equals("x²")) {
            try {
                double number = evaluate(currentText);
                txt_reslut.setText(removeZero(number * number));
                isStartNumber = true;
            } catch (Exception e) {
                txt_reslut.setText("ERROR!!!");
                isStartNumber = true;
            }
            return;
        }

        if (value.equals("√")) {
            try {
                double number = evaluate(currentText);
                if (number < 0) {
                    txt_reslut.setText("ERROR!!!");
                    isStartNumber = true;
                    return;
                }
                txt_reslut.setText(removeZero(Math.sqrt(number)));
                isStartNumber = true;
            } catch (Exception e) {
                txt_reslut.setText("ERROR!!!");
                isStartNumber = true;
            }
            return;
        }

        String symbol;
        switch (value) {
            case "x":  symbol = "×"; break;
            case "/":  symbol = "÷"; break;
            default:   symbol = value; break;
        }

        String current = txt_reslut.getText();
        if (!current.isEmpty()) {
            char last = current.charAt(current.length() - 1);
            if (last == '+' || last == '-' || last == '×' || last == '÷') {
                txt_reslut.setText(current.substring(0, current.length() - 1) + symbol);
                return;
            }
        }

        txt_reslut.appendText(symbol);
        isStartNumber = false;
    }

    @FXML
    void onEqualClick(ActionEvent event) {
        String currentText = txt_reslut.getText();
        if (currentText.isEmpty()) return;

        try {
            double result = evaluate(currentText);
            txt_reslut.setText(removeZero(result));
            isStartNumber = true;
        } catch (ArithmeticException e) {
            txt_reslut.setText("ERROR!!!");
            isStartNumber = true;
        } catch (Exception e) {
            txt_reslut.setText("ERROR!!!");
            isStartNumber = true;
        }
    }

    @FXML
    void onClearClick(ActionEvent event) {
        txt_reslut.clear();
        isStartNumber = true;
    }

    @FXML
    void onBackClick(ActionEvent event) {
        String text = txt_reslut.getText();
        if (!text.isEmpty())
            txt_reslut.setText(text.substring(0, text.length() - 1));
        if (txt_reslut.getText().isEmpty())
            isStartNumber = true;
    }

    @FXML
    void onDotClick(ActionEvent event) {
        String text = txt_reslut.getText();
        if (isStartNumber || text.isEmpty()) {
            txt_reslut.setText("0.");
            isStartNumber = false;
            return;
        }
        String[] parts = text.split("[+\\-×÷()]");
        String lastPart = parts[parts.length - 1];
        if (!lastPart.contains("."))
            txt_reslut.appendText(".");
    }

    @FXML
    void onBracketLeftClick(ActionEvent event) {
        String text = txt_reslut.getText();
        if (!text.isEmpty()) {
            char last = text.charAt(text.length() - 1);
            if (Character.isDigit(last) || last == ')') {
                txt_reslut.appendText("×(");
                isStartNumber = false;
                return;
            }
        }
        txt_reslut.appendText("(");
        isStartNumber = false;
    }

    @FXML
    void onBracketRightClick(ActionEvent event) {
        txt_reslut.appendText(")");
        isStartNumber = false;
    }

    @FXML
    void onPlusMinusClick(ActionEvent event) {
        String text = txt_reslut.getText();
        if (text.isEmpty() || text.equals("ERROR!!!")) return;
        try {
            double number = evaluate(text);
            txt_reslut.setText(removeZero(-number));
            isStartNumber = true;
        } catch (Exception e) {
            txt_reslut.setText("ERROR!!!");
            isStartNumber = true;
        }
    }

    private double evaluate(String expr) {
        expr = expr.trim()
                   .replace("×", "*")
                   .replace("÷", "/")
                   .replace("x", "*");

        final String e = expr;

        return new Object() {
            int pos = -1, ch;

            void nextChar() {
                ch = (++pos < e.length()) ? e.charAt(pos) : -1;
            }

            boolean eat(int charToEat) {
                while (ch == ' ') nextChar();
                if (ch == charToEat) { nextChar(); return true; }
                return false;
            }

            double parse() {
                nextChar();
                double x = parseExpr();
                if (pos < e.length())
                    throw new RuntimeException("Гэнэтийн тэмдэгт: " + (char) ch);
                return x;
            }

            double parseExpr() {
                double x = parseTerm();
                for (;;) {
                    if      (eat('+')) x += parseTerm();
                    else if (eat('-')) x -= parseTerm();
                    else return x;
                }
            }

            double parseTerm() {
                double x = parsePower();
                for (;;) {
                    if (eat('*')) x *= parsePower();
                    else if (eat('/')) {
                        double d = parsePower();
                        if (d == 0) throw new ArithmeticException("0-д хуваах боломжгүй");
                        x /= d;
                    }
                    else return x;
                }
            }

            double parsePower() {
                double x = parseFactor();
                if (pos < e.length() && e.charAt(pos) == '^'
                        && pos + 1 < e.length() && e.charAt(pos + 1) == '2') {
                    pos += 2;
                    nextChar();
                    x = x * x;
                }
                return x;
            }

            double parseFactor() {
                if (eat('+')) return parseFactor();
                if (eat('-')) return -parseFactor();

                double x;

                if (eat('(')) {
                    x = parseExpr();
                    if (!eat(')'))
                        throw new RuntimeException("')' олдсонгүй");
                } else if ((ch >= '0' && ch <= '9') || ch == '.') {
                    StringBuilder sb = new StringBuilder();
                    while ((ch >= '0' && ch <= '9') || ch == '.') {
                        sb.append((char) ch);
                        nextChar();
                    }
                    x = Double.parseDouble(sb.toString());
                } else {
                    throw new RuntimeException("Тэмдэгт алдаа: " + (char) ch);
                }

                return x;
            }

        }.parse();
    }

    private String removeZero(double number) {
        if (number == (long) number) return String.valueOf((long) number);
        return String.valueOf(number);
    }
}