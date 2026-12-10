import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class AnalizadorCSV {
    public static void main(String[] args) {
        Configuracion config = new Configuracion(args);

        System.out.println("Configuración de la aplicación");
        System.out.println("Archivo: " + config.getArchivo());
        System.out.println("Separador: " + config.getSeparador());
        System.out.println("Salida: " + config.getDirectorioSalida());
        System.out.println("Mostrar detalles: " + config.isMostrarDetalles());
        System.out.println("Máx. registros: " + config.getMaxRegistros());

        List<Double> valores = leerValores(config.getArchivo(), config.getSeparador(), config.getMaxRegistros());

        if (valores.isEmpty()) {
            System.out.println("No se encontraron datos numéricos para analizar.");
            return;
        }

        if (config.isMostrarDetalles()) {
            System.out.println("Valores leídos: " + valores);
        }

        double suma = 0.0;
        for (double v : valores) {
            suma += v;
        }
        double media = suma / valores.size();

        System.out.println("Total de registros procesados: " + valores.size());
        System.out.printf("Media: %.2f%n", media);
    }

    private static List<Double> leerValores(String rutaArchivo, String separador, int maxRegistros) {
        List<Double> valores = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(rutaArchivo))) {
            String linea;
            while ((linea = br.readLine()) != null && valores.size() < maxRegistros) {
                linea = linea.trim();
                if (linea.isEmpty()) {
                    continue;
                }
                String[] partes = linea.split(separador);
                for (String parte : partes) {
                    if (valores.size() >= maxRegistros) {
                        break;
                    }
                    try {
                        valores.add(Double.parseDouble(parte.trim()));
                    } catch (NumberFormatException e) {
                    }
                }
            }
        } catch (IOException e) {
            System.out.println("Error al leer el archivo CSV: " + rutaArchivo);
        }
        return valores;
    }
}