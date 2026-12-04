import java.lang.reflect.Field;
import java.util.Scanner;

public class ReflectionTask {
    static void change(String text, String newValue) throws Exception {
        Field value = String.class.getDeclaredField("value");
        Field coder = String.class.getDeclaredField("coder");

        value.setAccessible(true);
        coder.setAccessible(true);

        value.set(text, ((byte[]) value.get(newValue)).clone());
        coder.setByte(text, coder.getByte(newValue));
    }

    public static void main(String[] args) {
        try {
            String literal = "Hello";

            System.out.println("Literal before: " + literal);
            change(literal, "World");
            System.out.println("Literal after: " + literal);

            Scanner scanner = new Scanner(System.in);

            System.out.print("Enter text: ");
            String input = scanner.nextLine();

            System.out.println("Input before: " + input);
            change(input, "Changed");
            System.out.println("Input after: " + input);

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}
