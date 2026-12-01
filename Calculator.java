public class Calculator {
    public int add(int a, int b) {
        return a + b;
    }

    public int div(int a, int b) {
        if (b == 0) {
            throw new ArithmeticException("Division by zero");
        }
        return Math.floorDiv(a, b);
    }

    public int mult(int a, int b) {
        return a * b;
    }
}
