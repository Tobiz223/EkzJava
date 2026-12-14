package shapes;

public class Circle extends Figure {
    private double radius;

    public Circle() {
        this(1);
    }

    public Circle(double radius) {
        if (radius <= 0) {
            throw new IllegalArgumentException("Радіус має бути більший за 0");
        }
        this.radius = radius;
        update();
    }

    @Override
    public double calcArea() {
        return Math.PI * radius * radius;
    }

    @Override
    public double calcPerimeter() {
        return calcLength();
    }

    public double calcLength() {
        return 2 * Math.PI * radius;
    }

    public void printLength() {
        System.out.printf("%s: довжина кола = %.2f%n", getName(), calcLength());
    }

    @Override
    public String getName() {
        return "Круг";
    }

    @Override
    public String getParams() {
        return "r = " + radius;
    }

    @Override
    public String toLine() {
        return "circle;" + radius;
    }

    public double getRadius() {
        return radius;
    }
}
