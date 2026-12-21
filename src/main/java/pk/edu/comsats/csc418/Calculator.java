package pk.edu.comsats.csc418;

public class Calculator {
    public int add(int a, int b) { return a + b; }

    public int subtract(int a, int b) { return a - b; }

    public int multiply(int a, int b) { return a * b; }

    public int divide(int a, int b) {
        if (b == 0) {
            throw new IllegalArgumentException("Cannot divide by zero");
        }
        return a / b;
    }

    // Personal formula for N = 137: K = 4, C = 7
    public int score(int x) { return x * 4 + 7; }
}
