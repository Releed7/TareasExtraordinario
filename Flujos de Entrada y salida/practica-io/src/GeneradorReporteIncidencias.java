import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.DirectoryStream;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.PathMatcher;
import java.util.ArrayList;
import java.util.List;

public class GeneradorReporteIncidencias {

    public static void main(String[] args) {
        if (args.length < 1) {
            System.err.println("Uso: java GeneradorReporteIncidencias <ruta-archivo-o-directorio>");
            return;
        }

        Path rutaEntrada = Path.of(args[0]);

        if (!Files.exists(rutaEntrada)) {
            System.err.println("La ruta indicada no existe: " + rutaEntrada.toAbsolutePath());
            return;
        }

        System.out.println("Nombre: " + rutaEntrada.getFileName());
        System.out.println("Ruta absoluta: " + rutaEntrada.toAbsolutePath());

        try {
            System.out.println("Tamaño: " + Files.size(rutaEntrada) + " bytes");
            System.out.println("Última modificación: " + Files.getLastModifiedTime(rutaEntrada));
        } catch (IOException e) {
            System.err.println("Error al consultar metadatos de entrada: " + e.getMessage());
        }

        List<Path> archivosProcesar = new ArrayList<>();
        String etiquetaOrigen;

        if (Files.isDirectory(rutaEntrada)) {
            PathMatcher matcher = FileSystems.getDefault().getPathMatcher("glob:*.txt");
            etiquetaOrigen = rutaEntrada.getFileName() + " (*.txt)";
            try (DirectoryStream<Path> stream = Files.newDirectoryStream(rutaEntrada)) {
                for (Path entrada : stream) {
                    if (Files.isRegularFile(entrada) && matcher.matches(entrada.getFileName())) {
                        archivosProcesar.add(entrada);
                    }
                }
            } catch (IOException e) {
                System.err.println("Error al explorar el directorio de entrada: " + e.getMessage());
                return;
            }
        } else {
            archivosProcesar.add(rutaEntrada);
            etiquetaOrigen = rutaEntrada.getFileName().toString();
        }

        Path directorioSalida = Path.of("mesa-ayuda", "salida", "reportes");
        Path archivoReporte = directorioSalida.resolve("reporte-incidencias.txt");
        Path archivoAltas = directorioSalida.resolve("incidencias-alta.txt");

        int total = 0;
        int altas = 0;
        int medias = 0;
        int bajas = 0;
        List<String> resumenAltas = new ArrayList<>();

        try {
            Files.createDirectories(directorioSalida);

            try (PrintWriter reporte = new PrintWriter(Files.newBufferedWriter(archivoReporte));
                 PrintWriter reporteAltas = new PrintWriter(Files.newBufferedWriter(archivoAltas))) {

                for (Path archivoActual : archivosProcesar) {
                    try (BufferedReader lector = Files.newBufferedReader(archivoActual)) {
                        String linea;
                        while ((linea = lector.readLine()) != null) {
                            if (linea.isBlank()) {
                                continue;
                            }

                            String[] partes = linea.split("\\|", -1);
                            if (partes.length < 3) {
                                continue;
                            }

                            String id = partes[0].trim();
                            String descripcion = partes[1].trim();
                            String prioridad = partes[2].trim().toUpperCase();

                            total++;

                            switch (prioridad) {
                                case "ALTA" -> {
                                    altas++;
                                    reporteAltas.println(linea);
                                    resumenAltas.add(id + " - " + descripcion);
                                }
                                case "MEDIA" -> medias++;
                                case "BAJA" -> bajas++;
                                default -> System.err.println("Prioridad no reconocida en línea: " + linea);
                            }
                        }
                    }
                }

                reporte.println("REPORTE DE INCIDENCIAS");
                reporte.println("======================");
                reporte.println();
                reporte.println("Archivo procesado: " + etiquetaOrigen);
                reporte.println();
                reporte.println("Total de incidencias: " + total);
                reporte.println();
                reporte.println("Prioridad ALTA: " + altas);
                reporte.println("Prioridad MEDIA: " + medias);
                reporte.println("Prioridad BAJA: " + bajas);
                reporte.println();
                reporte.println("INCIDENCIAS DE ALTA PRIORIDAD");
                reporte.println("--");
                reporte.println();

                for (String itemAlta : resumenAltas) {
                    reporte.println(itemAlta);
                }

                System.out.println("Reportes generados en: " + directorioSalida.toAbsolutePath());
            }
        } catch (IOException e) {
            System.err.println("Error de E/S: " + e.getMessage());
        }
    }
}
