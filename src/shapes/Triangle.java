package shapes;

public class Triangle extends Figure {
    private double a;
    private double b;
    private double c;

    public Triangle() {
        this(3, 4, 5);
    }

    public Triangle(double a, double b, double c) {
        if (a <= 0 || b <= 0 || c <= 0) {
            throw new IllegalArgumentException("Сторони мають бути більші за 0");
        }
        if (a + b <= c || a + c <= b || b + c <= a) {
            throw new IllegalArgumentException("Трикутник з такими сторонами не існує");
        }
        this.a = a;
        this.b = b;
        this.c = c;
        update();
    }

    @Override
    public double calcArea() {
        double p = (a + b + c) / 2;
        return Math.sqrt(p * (p - a) * (p - b) * (p - c));
    }

    @Override
    public double calcPerimeter() {
        return a + b + c;
    }

    @Override
    public String getName() {
        return "Трикутник";
    }

    @Override
    public String getParams() {
        return "a = " + a + ", b = " + b + ", c = " + c;
    }

    @Override
    public String toLine() {
        return "triangle;" + a + ";" + b + ";" + c;
    }

    public double getA() {
        return a;
    }

    public double getB() {
        return b;
    }

    public double getC() {
        return c;
    }
}
