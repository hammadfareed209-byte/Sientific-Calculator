package com.example.scientificcalculator;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private EditText display;
    private String currentInput = "";
    private boolean resetDisplay = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        display = findViewById(R.id.display);
        setupButtonListeners();
    }

    private void setupButtonListeners() {
        // Number buttons
        int[] numberButtons = {R.id.btn_0, R.id.btn_1, R.id.btn_2, R.id.btn_3, R.id.btn_4,
                R.id.btn_5, R.id.btn_6, R.id.btn_7, R.id.btn_8, R.id.btn_9};

        for (int id : numberButtons) {
            findViewById(id).setOnClickListener(v -> {
                Button button = (Button) v;
                if (resetDisplay) {
                    currentInput = "";
                    resetDisplay = false;
                }
                currentInput += button.getText().toString();
                updateDisplay();
            });
        }

        // Basic operations
        findViewById(R.id.btn_plus).setOnClickListener(v -> appendOperator("+"));
        findViewById(R.id.btn_subtract).setOnClickListener(v -> appendOperator("-"));
        findViewById(R.id.btn_multiply).setOnClickListener(v -> appendOperator("*"));
        findViewById(R.id.btn_divide).setOnClickListener(v -> appendOperator("/"));

        // Scientific functions
        findViewById(R.id.btn_sin).setOnClickListener(v -> appendFunction("sin("));
        findViewById(R.id.btn_cos).setOnClickListener(v -> appendFunction("cos("));
        findViewById(R.id.btn_tan).setOnClickListener(v -> appendFunction("tan("));
        findViewById(R.id.btn_log).setOnClickListener(v -> appendFunction("log("));
        findViewById(R.id.btn_ln).setOnClickListener(v -> appendFunction("ln("));
        findViewById(R.id.btn_sqrt).setOnClickListener(v -> appendFunction("sqrt("));
        findViewById(R.id.btn_power).setOnClickListener(v -> appendOperator("^"));
        findViewById(R.id.btn_factorial).setOnClickListener(v -> appendOperator("!"));

        // Constants
        findViewById(R.id.btn_pi).setOnClickListener(v -> {
            if (resetDisplay) {
                currentInput = "";
                resetDisplay = false;
            }
            currentInput += "3.14159265359";
            updateDisplay();
        });

        findViewById(R.id.btn_exp).setOnClickListener(v -> {
            if (resetDisplay) {
                currentInput = "";
                resetDisplay = false;
            }
            currentInput += "2.71828182846";
            updateDisplay();
        });

        // Brackets
        findViewById(R.id.btn_open_bracket).setOnClickListener(v -> {
            if (resetDisplay) {
                currentInput = "";
                resetDisplay = false;
            }
            currentInput += "(";
            updateDisplay();
        });

        findViewById(R.id.btn_close_bracket).setOnClickListener(v -> {
            currentInput += ")";
            updateDisplay();
        });

        // Decimal point
        findViewById(R.id.btn_decimal).setOnClickListener(v -> {
            if (resetDisplay) {
                currentInput = "";
                resetDisplay = false;
            }
            currentInput += ".";
            updateDisplay();
        });

        // Clear button
        findViewById(R.id.btn_clear).setOnClickListener(v -> {
            currentInput = "";
            updateDisplay();
        });

        // Backspace button
        findViewById(R.id.btn_backspace).setOnClickListener(v -> {
            if (currentInput.length() > 0) {
                currentInput = currentInput.substring(0, currentInput.length() - 1);
                updateDisplay();
            }
        });

        // Equals button
        findViewById(R.id.btn_equals).setOnClickListener(v -> calculateResult());
    }

    private void appendOperator(String operator) {
        if (currentInput.length() > 0) {
            char lastChar = currentInput.charAt(currentInput.length() - 1);
            if (!isOperator(lastChar)) {
                currentInput += operator;
                updateDisplay();
            }
        }
    }

    private void appendFunction(String function) {
        if (resetDisplay) {
            currentInput = "";
            resetDisplay = false;
        }
        currentInput += function;
        updateDisplay();
    }

    private boolean isOperator(char c) {
        return c == '+' || c == '-' || c == '*' || c == '/' || c == '^';
    }

    private void updateDisplay() {
        if (currentInput.isEmpty()) {
            display.setText("0");
        } else {
            display.setText(currentInput);
        }
    }

    private void calculateResult() {
        try {
            // Basic expression evaluation
            String expression = currentInput;

            // Replace symbols for evaluation
            expression = expression.replace("×", "*");
            expression = expression.replace("÷", "/");

            // Handle scientific functions
            expression = evaluateScientificFunctions(expression);

            // Use built-in expression evaluator or create custom one
            double result = evaluateExpression(expression);
            currentInput = String.valueOf(result);
            resetDisplay = true;
            updateDisplay();

        } catch (Exception e) {
            display.setText("Error");
            currentInput = "";
            resetDisplay = true;
        }
    }

    private String evaluateScientificFunctions(String expression) {
        // This is a simplified version - you might want to use a proper expression parser
        expression = expression.replace("sin(", "Math.sin(");
        expression = expression.replace("cos(", "Math.cos(");
        expression = expression.replace("tan(", "Math.tan(");
        expression = expression.replace("log(", "Math.log10(");
        expression = expression.replace("ln(", "Math.log(");
        expression = expression.replace("sqrt(", "Math.sqrt(");
        expression = expression.replace("π", "3.14159265359");
        expression = expression.replace("e", "2.71828182846");

        return expression;
    }

    private double evaluateExpression(String expression) {
        // For a production app, consider using a proper expression evaluator library
        // This is a basic implementation

        try {
            // Remove any remaining brackets and evaluate basic arithmetic
            return new Object() {
                int pos = -1, ch;

                void nextChar() {
                    ch = (++pos < expression.length()) ? expression.charAt(pos) : -1;
                }

                boolean eat(int charToEat) {
                    while (ch == ' ') nextChar();
                    if (ch == charToEat) {
                        nextChar();
                        return true;
                    }
                    return false;
                }

                double parse() {
                    nextChar();
                    double x = parseExpression();
                    if (pos < expression.length()) throw new RuntimeException("Unexpected: " + (char)ch);
                    return x;
                }

                double parseExpression() {
                    double x = parseTerm();
                    for (;;) {
                        if (eat('+')) x += parseTerm();
                        else if (eat('-')) x -= parseTerm();
                        else return x;
                    }
                }

                double parseTerm() {
                    double x = parseFactor();
                    for (;;) {
                        if (eat('*')) x *= parseFactor();
                        else if (eat('/')) x /= parseFactor();
                        else return x;
                    }
                }

                double parseFactor() {
                    if (eat('+')) return parseFactor();
                    if (eat('-')) return -parseFactor();

                    double x;
                    int startPos = this.pos;
                    if (eat('(')) {
                        x = parseExpression();
                        eat(')');
                    } else if ((ch >= '0' && ch <= '9') || ch == '.') {
                        while ((ch >= '0' && ch <= '9') || ch == '.') nextChar();
                        x = Double.parseDouble(expression.substring(startPos, this.pos));
                    } else if (ch >= 'a' && ch <= 'z') {
                        while (ch >= 'a' && ch <= 'z') nextChar();
                        String func = expression.substring(startPos, this.pos);
                        x = parseFactor();
                        if (func.equals("sqrt")) x = Math.sqrt(x);
                        else if (func.equals("sin")) x = Math.sin(Math.toRadians(x));
                        else if (func.equals("cos")) x = Math.cos(Math.toRadians(x));
                        else if (func.equals("tan")) x = Math.tan(Math.toRadians(x));
                        else if (func.equals("log")) x = Math.log10(x);
                        else if (func.equals("ln")) x = Math.log(x);
                        else throw new RuntimeException("Unknown function: " + func);
                    } else {
                        throw new RuntimeException("Unexpected: " + (char)ch);
                    }

                    if (eat('^')) x = Math.pow(x, parseFactor());
                    if (eat('!')) x = factorial((int)x);

                    return x;
                }
            }.parse();
        } catch (Exception e) {
            throw new RuntimeException("Invalid expression");
        }
    }

    private double factorial(int n) {
        if (n < 0) throw new RuntimeException("Factorial of negative number");
        double result = 1;
        for (int i = 2; i <= n; i++) {
            result *= i;
        }
        return result;
    }
}