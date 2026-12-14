package shapes;

public abstract class Figure {
    protected double area;
    protected double perimeter;

    public Figure() {
        this(0, 0);
    }

    public Figure(double area, double perimeter) {
        this.area = area;
        this.perimeter = perimeter;
    }

    public abstract double calcArea();

    public abstract double calcPerimeter();

    public abstract String getName();

    public abstract String getParams();

    public abstract String toLine();

    protected void update() {
        area = calcArea();
        perimeter = calcPerimeter();
    }

    public double getArea() {
        return area;
    }

    public double getPerimeter() {
        return perimeter;
    }

    public void printArea() {
        System.out.printf("%s: площа = %.2f%n", getName(), area);
    }

    public void printPerimeter() {
        System.out.printf("%s: периметр = %.2f%n", getName(), perimeter);
    }

    @Override
    public String toString() {
        return getName() + " (" + getParams() + ")";
    }
}
