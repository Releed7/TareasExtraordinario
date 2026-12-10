import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;

public class ConvertirMayusculas {
    public static void main(String[] args) {
        try {
            Files.createDirectories(Path.of("salida"));
            try (BufferedReader entrada = new BufferedReader(new FileReader("datos/mensaje.txt"));
                 PrintWriter salida = new PrintWriter(new FileWriter("salida/mensaje-mayusculas.txt"))) {

                String linea;
                while ((linea = entrada.readLine()) != null) {
                    salida.println(linea.toUpperCase());
                }

                System.out.println("Archivo transformado a mayúsculas correctamente.");
            }
        } catch (IOException e) {
            System.err.println("Error: " + e.getMessage());
        }
    }
}
