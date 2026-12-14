package shapes;

public class Rhombus extends Figure {
    private double d1;
    private double d2;

    public Rhombus() {
        this(6, 8);
    }

    public Rhombus(double d1, double d2) {
        if (d1 <= 0 || d2 <= 0) {
            throw new IllegalArgumentException("Діагоналі мають бути більші за 0");
        }
        this.d1 = d1;
        this.d2 = d2;
        update();
    }

    @Override
    public double calcArea() {
        return d1 * d2 / 2;
    }

    @Override
    public double calcPerimeter() {
        return 4 * getSide();
    }

    public double getSide() {
        return Math.sqrt(d1 * d1 / 4 + d2 * d2 / 4);
    }

    @Override
    public String getName() {
        return "Ромб";
    }

    @Override
    public String getParams() {
        return "d1 = " + d1 + ", d2 = " + d2;
    }

    @Override
    public String toLine() {
        return "rhombus;" + d1 + ";" + d2;
    }

    public double getD1() {
        return d1;
    }

    public double getD2() {
        return d2;
    }
}
