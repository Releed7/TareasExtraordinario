import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

public class ProcesadorCalificaciones {

    public static void main(String[] args) {
        if (args.length < 1) {
            System.out.println("Uso:");
            System.out.println("java ProcesadorCalificaciones <archivo>");
            return;
        }

        String rutaArchivo = args[0];

        try {
            double promedio = calcularPromedio(rutaArchivo);
            System.out.printf("Promedio de valores válidos: %.2f%n", promedio);
        } catch (IOException e) {
            System.err.println("Error de entrada/salida al leer '" + rutaArchivo + "': " + e.getMessage());
        } catch (SinDatosValidosException e) {
            System.err.println("No se pudo calcular el promedio: " + e.getMessage());
        }
    }

    /**
     * Lee un archivo de texto con calificaciones, ignora líneas vacías o no numéricas,
     * informa valores fuera de rango y calcula el promedio de las calificaciones válidas.
     *
     * @param archivo ruta del archivo de calificaciones
     * @return promedio aritmético de las calificaciones válidas
     * @throws IOException si ocurre un error al abrir o leer el archivo
     * @throws SinDatosValidosException si no se encuentra ninguna calificación válida
     */
    public static double calcularPromedio(String archivo) throws IOException, SinDatosValidosException {
        double suma = 0;
        int contador = 0;

        try (BufferedReader lector = new BufferedReader(new FileReader(archivo))) {
            String linea;

            while ((linea = lector.readLine()) != null) {
                String limpia = linea.trim();

                if (limpia.isEmpty()) {
                    System.err.println("Línea vacía ignorada.");
                    continue;
                }

                try {
                    int calificacion = Integer.parseInt(limpia);
                    validarCalificacion(calificacion);

                    suma += calificacion;
                    contador++;
                    System.out.println("Calificación válida: " + calificacion);
                } catch (NumberFormatException e) {
                    System.err.println("Dato ignorado: " + limpia);
                } catch (CalificacionInvalidaException e) {
                    System.err.println(e.getMessage());
                }
            }
        }

        if (contador == 0) {
            throw new SinDatosValidosException("El archivo no contiene calificaciones válidas.");
        }

        return suma / contador;
    }

    /**
     * Verifica que una calificación entera esté dentro del rango permitido (0 a 100).
     *
     * @param calificacion valor numérico de la calificación
     * @throws CalificacionInvalidaException si la calificación es menor que 0 o mayor que 100
     */
    public static void validarCalificacion(int calificacion) throws CalificacionInvalidaException {
        if (calificacion < 0 || calificacion > 100) {
            throw new CalificacionInvalidaException("Calificación fuera de rango: " + calificacion);
        }
    }
}