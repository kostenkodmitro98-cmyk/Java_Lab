import java.io.IOException;
import java.util.*;
import java.util.logging.*;

abstract class Shape implements java.io.Serializable {
    private static final long serialVersionUID = 1L;
    String color;

    Shape(String color) {
        this.color = color;
    }

    abstract double area();
}

class Rectangle extends Shape {
    private static final long serialVersionUID = 1L;
    double a, b;

    Rectangle(String color, double a, double b) {
        super(color);
        this.a = a;
        this.b = b;
    }

    double area() {
        return a * b;
    }
}

class Circle extends Shape {
    private static final long serialVersionUID = 1L;
    double radius;

    Circle(String color, double radius) {
        super(color);
        this.radius = radius;
    }

    double area() {
        return Math.PI * radius * radius;
    }
}

class Triangle extends Shape {
    private static final long serialVersionUID = 1L;
    double base, height;

    Triangle(String color, double base, double height) {
        super(color);
        this.base = base;
        this.height = height;
    }

    double area() {
        return base * height / 2;
    }
}

public class Main {
    private static final Logger logger = Logger.getLogger(Main.class.getName());

    private static ResourceBundle text = ResourceBundle.getBundle(
            "location.messages", Locale.forLanguageTag("uk"));

    private static Shape[] shapes = {
            new Rectangle("Red", 4, 5),
            new Circle("Blue", 3),
            new Triangle("Green", 3, 4),
            new Rectangle("Yellow", 2, 2),
            new Circle("Red", 5),
            new Triangle("Blue", 4, 5),
            new Rectangle("Green", 3, 6),
            new Circle("Yellow", 2),
            new Triangle("Red", 5, 5),
            new Rectangle("Blue", 1, 10)
    };

    static void setupLogging() throws IOException {
        logger.setUseParentHandlers(false);
        logger.setLevel(Level.FINE);

        ConsoleHandler console = new ConsoleHandler();
        console.setLevel(Level.WARNING);
        logger.addHandler(console);

        FileHandler file = new FileHandler("lab10.log", true);
        file.setFormatter(new SimpleFormatter());
        file.setLevel(Level.FINE);
        logger.addHandler(file);
    }

    static void printShapes() {
        for (Shape shape : shapes) {
            String kind = text.getString("shape." +
                    shape.getClass().getSimpleName().toLowerCase(Locale.ROOT));

            System.out.printf("%s (%s: %s, %s: %.2f)%n",
                    kind, text.getString("color"), shape.color,
                    text.getString("area"), shape.area());
        }

        logger.fine("Shapes displayed");
    }

    public static void main(String[] args) throws IOException {
        setupLogging();
        logger.info("Program started");

        Scanner scanner = new Scanner(System.in);

        while (true) {
            System.out.println("\n" + text.getString("menu"));

            for (int i = 1; i <= 5; i++) {
                System.out.println(i + ". " + text.getString("option." + i));
            }

            System.out.println("0. " + text.getString("option.0"));
            System.out.print(text.getString("choice"));

            String choice = scanner.nextLine();

            try {
                switch (choice) {
                    case "1" -> printShapes();

                    case "2" -> {
                        double total = Arrays.stream(shapes)
                                .mapToDouble(Shape::area).sum();

                        System.out.printf("%s: %.2f%n",
                                text.getString("total"), total);

                        logger.fine("Total area calculated");
                    }

                    case "3" -> {
                        System.out.print(text.getString("filename"));
                        FileManager.save(scanner.nextLine(), shapes);
                        System.out.println(text.getString("saved"));
                        logger.info("Shapes saved");
                    }

                    case "4" -> {
                        System.out.print(text.getString("filename"));
                        shapes = FileManager.load(scanner.nextLine());
                        System.out.println(text.getString("loaded"));
                        logger.info("Shapes loaded");
                    }

                    case "5" -> {
                        System.out.print(text.getString("language"));
                        String lang = scanner.nextLine()
                                .trim().toLowerCase(Locale.ROOT);

                        if (!lang.equals("uk") && !lang.equals("en")) {
                            System.out.println(text.getString("invalidLanguage"));
                            logger.warning("Unsupported language: " + lang);
                        } else {
                            text = ResourceBundle.getBundle(
                                    "location.messages",
                                    Locale.forLanguageTag(lang));

                            logger.info("Language changed: " + lang);
                        }
                    }

                    case "0" -> {
                        logger.info("Program finished");
                        return;
                    }

                    default -> {
                        System.out.println(text.getString("invalid"));
                        logger.warning("Invalid menu option: " + choice);
                    }
                }
            } catch (Exception e) {
                System.out.println(text.getString("error") + ": " + e.getMessage());
                logger.log(Level.SEVERE, "Operation failed", e);
            }
        }
    }
}
