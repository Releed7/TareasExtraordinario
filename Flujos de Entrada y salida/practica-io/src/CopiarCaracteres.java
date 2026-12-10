import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class CopiarCaracteres {
    public static void main(String[] args) {
        try {
            Files.createDirectories(Path.of("salida"));
            try (FileReader entrada = new FileReader("datos/mensaje.txt");
                 FileWriter salida = new FileWriter("salida/copia-caracteres.txt")) {

                int caracter;
                while ((caracter = entrada.read()) != -1) {
                    salida.write(caracter);
                }

                System.out.println("Archivo copiado por caracteres correctamente.");
            }
        } catch (IOException e) {
            System.err.println("Error: " + e.getMessage());
        }
    }
}
