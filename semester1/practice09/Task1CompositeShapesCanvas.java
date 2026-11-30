package semester1.practice09;

public class Task1CompositeShapesCanvas {
    public static void main(String[] args) {
        System.out.println("================ ГЕОМЕТРИЧНЕ ПОЛОТНО (КОМПОЗИЦІЯ + ABSTRACT) ================");

        Point2D circleCenter = new Point2D(0, 0);
        Circle2D circle = new Circle2D("Коло-А", circleCenter, 5);
        Rectangle2D rectangle = new Rectangle2D("Плита-Б", new Point2D(10, 5), 4, 6);
        RightTriangle2D triangle = new RightTriangle2D("Клин-В", new Point2D(-3, 2), 3, 4);

        circleCenter.translate(100, 100);
        Point2D leaked = circle.getAnchorPoint();
        leaked.translate(-500, -500);

        GeometryCanvas canvas = new GeometryCanvas("Інженерне креслення №1");
        canvas.addShape(circle);
        canvas.addShape(rectangle);
        canvas.addShape(triangle);

        System.out.print(canvas);
        System.out.println("-----------------------------------------------------------------------------");
        System.out.println("Сумарна площа креслення:    " + CanvasText.fix(canvas.getTotalArea(), 2) + " кв.од.");
        System.out.println("Сумарний периметр:          " + CanvasText.fix(canvas.getTotalPerimeter(), 2) + " од.");
        AbstractShape2D largest = canvas.findLargestShape();
        System.out.println("Найбільша фігура:           " + largest.getName() + " (S = " + CanvasText.fix(largest.getArea(), 2) + ")");

        System.out.println("-> Переміщуємо всі фігури полотна на вектор (+5.0; -2.0)...");
        canvas.moveAllShapes(5.0, -2.0);
        System.out.println("Новий центр 'Коло-А': " + circle.getAnchorPoint());
        System.out.println("=============================================================================");
    }
}

class CanvasText {
    public static String fix(double value, int digits) {
        long power = 1;
        for (int i = 0; i < digits; i++) {
            power *= 10;
        }
        long scaled = Math.round(Math.abs(value) * power);
        String sign = (value < 0 && scaled != 0) ? "-" : "";
        if (digits == 0) {
            return sign + scaled;
        }
        String fraction = "" + (scaled % power);
        while (fraction.length() < digits) {
            fraction = "0" + fraction;
        }
        return sign + (scaled / power) + "." + fraction;
    }
}

class Point2D {
    private double x;
    private double y;

    public Point2D(double x, double y) {
        this.x = x;
        this.y = y;
    }

    public Point2D(Point2D other) {
        this.x = other.x;
        this.y = other.y;
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public void translate(double dx, double dy) {
        x += dx;
        y += dy;
    }

    public double distanceTo(Point2D other) {
        double dx = x - other.x;
        double dy = y - other.y;
        return Math.sqrt(dx * dx + dy * dy);
    }

    @Override
    public String toString() {
        return "(" + CanvasText.fix(x, 2) + "; " + CanvasText.fix(y, 2) + ")";
    }
}

abstract class AbstractShape2D {
    private final String name;
    private final Point2D anchorPoint;

    public AbstractShape2D(String name, Point2D anchorPoint) {
        this.name = name;
        this.anchorPoint = (anchorPoint != null) ? new Point2D(anchorPoint) : new Point2D(0, 0);
    }

    public String getName() {
        return name;
    }

    public Point2D getAnchorPoint() {
        return new Point2D(anchorPoint);
    }

    public void moveBy(double dx, double dy) {
        anchorPoint.translate(dx, dy);
    }

    public abstract double getArea();

    public abstract double getPerimeter();

    protected abstract String describeParameters();

    @Override
    public String toString() {
        return getClass().getSimpleName() + "[name='" + name + "', center=" + anchorPoint + ", "
                + describeParameters() + " | S=" + CanvasText.fix(getArea(), 2)
                + ", P=" + CanvasText.fix(getPerimeter(), 2) + "]";
    }
}

class Circle2D extends AbstractShape2D {
    private double radius;

    public Circle2D(String name, Point2D anchorPoint, double radius) {
        super(name, anchorPoint);
        if (radius <= 0) {
            throw new IllegalArgumentException("Радіус повинен бути більшим за 0");
        }
        this.radius = radius;
    }

    @Override
    public double getArea() {
        return Math.PI * radius * radius;
    }

    @Override
    public double getPerimeter() {
        return 2 * Math.PI * radius;
    }

    @Override
    protected String describeParameters() {
        return "r=" + CanvasText.fix(radius, 2);
    }
}

class Rectangle2D extends AbstractShape2D {
    private double width;
    private double height;

    public Rectangle2D(String name, Point2D anchorPoint, double width, double height) {
        super(name, anchorPoint);
        if (width <= 0 || height <= 0) {
            throw new IllegalArgumentException("Сторони прямокутника повинні бути більшими за 0");
        }
        this.width = width;
        this.height = height;
    }

    @Override
    public double getArea() {
        return width * height;
    }

    @Override
    public double getPerimeter() {
        return 2 * (width + height);
    }

    @Override
    protected String describeParameters() {
        return CanvasText.fix(width, 2) + "x" + CanvasText.fix(height, 2);
    }
}

class RightTriangle2D extends AbstractShape2D {
    private double legA;
    private double legB;

    public RightTriangle2D(String name, Point2D anchorPoint, double legA, double legB) {
        super(name, anchorPoint);
        if (legA <= 0 || legB <= 0) {
            throw new IllegalArgumentException("Катети повинні бути більшими за 0");
        }
        this.legA = legA;
        this.legB = legB;
    }

    public double getHypotenuse() {
        return Math.sqrt(legA * legA + legB * legB);
    }

    @Override
    public double getArea() {
        return 0.5 * legA * legB;
    }

    @Override
    public double getPerimeter() {
        return legA + legB + getHypotenuse();
    }

    @Override
    protected String describeParameters() {
        return "a=" + CanvasText.fix(legA, 2) + ", b=" + CanvasText.fix(legB, 2)
                + ", c=" + CanvasText.fix(getHypotenuse(), 2);
    }
}

class GeometryCanvas {
    private final String title;
    private final AbstractShape2D[] shapes = new AbstractShape2D[5];
    private int count = 0;

    public GeometryCanvas(String title) {
        this.title = title;
    }

    public boolean addShape(AbstractShape2D shape) {
        if (shape == null || count == shapes.length) {
            System.out.println("Не вдалося додати фігуру на полотно '" + title + "'");
            return false;
        }
        shapes[count++] = shape;
        return true;
    }

    public double getTotalArea() {
        double sum = 0;
        for (int i = 0; i < count; i++) {
            sum += shapes[i].getArea();
        }
        return sum;
    }

    public double getTotalPerimeter() {
        double sum = 0;
        for (int i = 0; i < count; i++) {
            sum += shapes[i].getPerimeter();
        }
        return sum;
    }

    public AbstractShape2D findLargestShape() {
        AbstractShape2D largest = null;
        for (int i = 0; i < count; i++) {
            if (largest == null || shapes[i].getArea() > largest.getArea()) {
                largest = shapes[i];
            }
        }
        return largest;
    }

    public void moveAllShapes(double dx, double dy) {
        for (int i = 0; i < count; i++) {
            shapes[i].moveBy(dx, dy);
        }
    }

    @Override
    public String toString() {
        String result = "Полотно: '" + title + "' (Фігур: " + count + "/" + shapes.length + ")\n";
        for (int i = 0; i < count; i++) {
            result += "  " + (i + 1) + ". " + shapes[i] + "\n";
        }
        return result;
    }
}