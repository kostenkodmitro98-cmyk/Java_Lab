import java.io.*;

public class FileManager {
    public static void save(String filename, Shape[] shapes) throws IOException {
        try (ObjectOutputStream out = new ObjectOutputStream(
                new FileOutputStream(filename))) {
            out.writeObject(shapes);
        }
    }

    public static Shape[] load(String filename)
            throws IOException, ClassNotFoundException {

        try (ObjectInputStream in = new ObjectInputStream(
                new FileInputStream(filename))) {
            return (Shape[]) in.readObject();
        }
    }
}
