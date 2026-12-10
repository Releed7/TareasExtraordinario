# Práctica: Entrada y Salida en Java (`java.io` y `java.nio.file`)

**Universidad de Sonora**  
**Asignatura:** Desarrollo de Sistemas III  
**Proyecto:** `practica-io`

---

## 1. Objetivo de aprendizaje

Al finalizar la práctica, se seleccionan y utilizan mecanismos de entrada/salida de Java para leer, escribir, copiar y procesar información almacenada en archivos, diferenciando entre flujos de bytes, flujos de caracteres, flujos con búfer y las facilidades de `java.nio.file`.

Competencias cubiertas:
- Explicar el modelo entrada–proceso–salida basado en *streams*.
- Diferenciar flujos de bytes y flujos de caracteres.
- Utilizar `FileInputStream` y `FileOutputStream`.
- Utilizar `FileReader` y `FileWriter`.
- Procesar archivos de texto por líneas con `BufferedReader`.
- Generar archivos mediante `PrintWriter`.
- Explicar la utilidad de los flujos con búfer.
- Utilizar `Path`, `Paths`/`Path.of()` y `Files`.
- Diferenciar rutas relativas y absolutas.
- Consultar propiedades y realizar operaciones básicas sobre archivos.
- Seleccionar el mecanismo de E/S adecuado según el problema.

---

## 2. Conceptos iniciales

```text
                INPUT STREAM
                     │
                     ▼
Fuente ───────► Programa
                     │
                     ▼
                OUTPUT STREAM
                     │
                     ▼
                   Destino
```

Un flujo de entrada permite leer datos de una fuente y un flujo de salida permite escribirlos hacia un destino.

---

## 3. Estructura del proyecto

```text
practica-io/
├── README.md
├── src/
│   ├── CopiarBytes.java
│   ├── CopiarCaracteres.java
│   ├── LeerLineas.java
│   ├── ConvertirMayusculas.java
│   ├── ExplorarPath.java
│   ├── InformacionArchivo.java
│   └── GeneradorReporteIncidencias.java
├── datos/
│   └── mensaje.txt
└── mesa-ayuda/
    ├── entrada/
    │   └── incidencias.txt
    └── salida/
        └── reportes/
            ├── reporte-incidencias.txt
            └── incidencias-alta.txt
```

### Archivos de entrada iniciales

#### `datos/mensaje.txt`
```text
Universidad de Sonora
Desarrollo de Sistemas III
Práctica de entrada y salida en Java

Java proporciona diferentes mecanismos para trabajar
con archivos y flujos de información.
```

#### `mesa-ayuda/entrada/incidencias.txt`
```text
INC-001|Impresora sin conexión|MEDIA
INC-002|Servidor de correo no responde|ALTA
INC-003|Actualizar navegador|BAJA
INC-004|Usuario no puede iniciar sesión|ALTA
INC-005|Instalar aplicación de oficina|MEDIA
INC-006|Falla del servidor de archivos|ALTA
```

---

## 4. Actividades guiadas (Partes I a VII)

### Parte I. Flujos de bytes — `CopiarBytes.java`

Los flujos de bytes trabajan con unidades de 8 bits (`InputStream` y `OutputStream`; para archivos se utilizan `FileInputStream` y `FileOutputStream`).

```java
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class CopiarBytes {
    public static void main(String[] args) {
        String origen = "datos/mensaje.txt";
        String destino = "salida/copia-bytes.txt";

        try {
            Files.createDirectories(Path.of("salida"));
            try (FileInputStream entrada = new FileInputStream(origen);
                 FileOutputStream salida = new FileOutputStream(destino)) {

                int dato;
                while ((dato = entrada.read()) != -1) {
                    salida.write(dato);
                }

                System.out.println("Archivo copiado correctamente.");
            }
        } catch (IOException e) {
            System.err.println("Error de E/S: " + e.getMessage());
        }
    }
}
```

#### Preguntas de la Actividad 1
1. **¿Por qué `read()` devuelve un `int`?** Porque los bytes válidos ocupan el rango de `0` a `255` (o `-128` a `127` con signo), y se requiere un valor fuera de ese rango para indicar el fin del flujo sin confundirlo con un byte real.
2. **¿Qué significa `-1`?** Significa *End of File* (EOF): ya no hay más datos por leer en el flujo.
3. **¿Qué representa la variable `dato`?** Representa el byte leído en cada iteración (de `0` a `255`), o `-1` al llegar al final.
4. **¿Podría utilizarse este mecanismo para copiar una imagen?** Sí, porque una imagen es una secuencia de bytes binarios y copiarla byte a byte preserva su integridad sin alterar codificaciones de texto.

---

### Parte II. Flujos de caracteres — `CopiarCaracteres.java`

Java representa internamente caracteres en Unicode y los flujos de caracteres (`Reader` / `Writer`, como `FileReader` y `FileWriter`) realizan la traducción entre caracteres y la codificación externa.

```java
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
```

```text
FileInputStream    FileOutputStream
        │                 │
        └──── bytes ──────┘

FileReader          FileWriter
        │                 │
        └── caracteres ───┘
```

- **Pregunta de decisión:** Para procesar un archivo `.txt` utilizaría flujos de caracteres (`FileReader` / `FileWriter`, idealmente con `BufferedReader` / `PrintWriter`). Para copiar un archivo `.jpg` utilizaría flujos de bytes (`FileInputStream` / `FileOutputStream` o `Files.copy`), ya que es un archivo binario.

---

### Parte III. Procesamiento por líneas — `LeerLineas.java`

```java
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

public class LeerLineas {
    public static void main(String[] args) {
        try (BufferedReader lector = new BufferedReader(new FileReader("datos/mensaje.txt"))) {
            String linea;
            int numeroLinea = 1;

            while ((linea = lector.readLine()) != null) {
                System.out.printf("%02d: %s%n", numeroLinea, linea);
                numeroLinea++;
            }
        } catch (IOException e) {
            System.err.println("Error: " + e.getMessage());
        }
    }
}
```

---

### Parte IV. Flujos con búfer — `ConvertirMayusculas.java`

Los búferes acumulan datos temporalmente en memoria para reducir llamadas directas al sistema operativo.

```java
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
```

```text
Entrada → Transformación → Salida
```

---

### Parte V. Rutas y `Path` — `ExplorarPath.java`

```java
import java.nio.file.Path;

public class ExplorarPath {
    public static void main(String[] args) {
        Path ruta = Path.of("datos", "mensaje.txt");

        System.out.println("Ruta: " + ruta);
        System.out.println("Archivo: " + ruta.getFileName());
        System.out.println("Padre: " + ruta.getParent());
        System.out.println("Número de elementos: " + ruta.getNameCount());
        System.out.println("Ruta absoluta: " + ruta.toAbsolutePath());
    }
}
```

---

### Parte VI. Clase `Files` — `InformacionArchivo.java`

```java
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class InformacionArchivo {
    public static void main(String[] args) {
        Path archivo = Path.of("datos", "mensaje.txt");

        System.out.println("Existe: " + Files.exists(archivo));
        System.out.println("Es archivo: " + Files.isRegularFile(archivo));
        System.out.println("Se puede leer: " + Files.isReadable(archivo));

        try {
            System.out.println("Tamaño: " + Files.size(archivo) + " bytes");
            System.out.println("Última modificación: " + Files.getLastModifiedTime(archivo));
        } catch (IOException e) {
            System.err.println("No fue posible consultar el archivo.");
        }
    }
}
```

---

### Parte VII. Crear directorios y archivos

```java
Path directorio = Path.of("salida", "reportes", "procesados");
Files.createDirectories(directorio);

Path archivo = directorio.resolve("resultado.txt");
if (!Files.exists(archivo)) {
    Files.createFile(archivo);
}
```

---

## 5. Archivos temporales y patrones glob (Partes VIII y IX)

### Parte VIII. Archivos temporales

```java
Path temporal = Files.createTempFile("dsi-", ".tmp");
System.out.println(temporal);

Path directorioTemporal = Files.createTempDirectory("dsi-");
System.out.println(directorioTemporal);
```

- **Pregunta:** ¿En qué situaciones podría ser conveniente utilizar un archivo temporal en lugar de un archivo permanente? Cuando se necesitan archivos intermedios de trabajo, cachés o respaldos de corta duración durante un procesamiento, pruebas o transferencias que no deben persistir ni colisionar con otros archivos tras terminar la ejecución.

### Parte IX. Selección de archivos mediante patrones *glob*

| Patrón | Coincidencias esperadas |
| :--- | :--- |
| `*.txt` | Archivos `.txt` |
| `*.csv` | Archivos `.csv` |
| `foto?.jpg` | `foto1.jpg`, `fotoA.jpg`, etc. |
| `[abc].txt` | `a.txt`, `b.txt`, `c.txt` |

#### Miniactividad
1. Seleccionar todos los archivos Java: `*.java`
2. Seleccionar todos los archivos CSV: `*.csv`
3. Seleccionar `reporte1.txt` a `reporte9.txt`: `reporte[1-9].txt`
4. Seleccionar archivos que comiencen con `log`: `log*`

---

## 6. Parte X. NIO: Channels y Buffers

```text
             lectura
Channel ─────────────► Buffer
                         │
                         ▼
                     Programa

             escritura
Programa ─► Buffer ─────────────► Channel
```

- **Canales (*Channels*):** `FileChannel`, `DatagramChannel`, `SocketChannel`, `ServerSocketChannel`.
- **Búferes (*Buffers*):** `ByteBuffer`, `CharBuffer`, `IntBuffer`, `DoubleBuffer`.

---

## 7. Parte XI y XVIII. Actividad integradora y reto adicional

### `src/GeneradorReporteIncidencias.java`

Soporta recibir un archivo de incidencias (como `mesa-ayuda/entrada/incidencias.txt`) o un directorio (como `mesa-ayuda/entrada`) para consolidar únicamente los archivos `*.txt` mediante `PathMatcher` (`glob:*.txt`), generando `reporte-incidencias.txt` e `incidencias-alta.txt` en `mesa-ayuda/salida/reportes/`.

```java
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
```

### Salida esperada de los reportes

#### `mesa-ayuda/salida/reportes/reporte-incidencias.txt`
```text
REPORTE DE INCIDENCIAS
======================

Archivo procesado: incidencias.txt

Total de incidencias: 6

Prioridad ALTA: 3
Prioridad MEDIA: 2
Prioridad BAJA: 1

INCIDENCIAS DE ALTA PRIORIDAD
--

INC-002 - Servidor de correo no responde
INC-004 - Usuario no puede iniciar sesión
INC-006 - Falla del servidor de archivos
```

#### `mesa-ayuda/salida/reportes/incidencias-alta.txt`
```text
INC-002|Servidor de correo no responde|ALTA
INC-004|Usuario no puede iniciar sesión|ALTA
INC-006|Falla del servidor de archivos|ALTA
```

---

## 8. Compilación y ejecución

```bash
mkdir -p out
javac -encoding UTF-8 -d out src/*.java
java -cp out CopiarBytes
java -cp out CopiarCaracteres
java -cp out LeerLineas
java -cp out ConvertirMayusculas
java -cp out ExplorarPath
java -cp out InformacionArchivo
java -cp out GeneradorReporteIncidencias mesa-ayuda/entrada/incidencias.txt
```

Para probar el reto adicional sobre el directorio de entrada (procesando solo `*.txt`):

```bash
java -cp out GeneradorReporteIncidencias mesa-ayuda/entrada
```

---

## 9. Mapa conceptual de repaso

```text
                   Java I/O
                      │
       ┌──────────────┴──────────────┐
       │                             │
    Streams                     java.nio.file
       │                             │
 ┌─────┴──────┐                ┌─────┴─────┐
 │            │                │           │
Bytes     Caracteres          Path        Files
 │            │
 │       BufferedReader
 │       PrintWriter
 │
FileInputStream
FileOutputStream
```

---

## 10. Preguntas de reflexión

1. **¿Qué es un *stream*?** Es una abstracción secuencial de datos por la que fluye información desde una fuente o hacia un destino.
2. **¿Cuál es la diferencia entre un *input stream* y un *output stream*?** Un *input stream* lee datos desde una fuente hacia el programa; un *output stream* escribe datos desde el programa hacia un destino.
3. **¿Cuál es la diferencia entre flujos de bytes y caracteres?** Los flujos de bytes trabajan con datos binarios de 8 bits sin interpretar texto, mientras que los flujos de caracteres convierten entre bytes codificados y caracteres Unicode.
4. **¿Cuándo utilizaría `FileInputStream` en lugar de `FileReader`?** Cuando se trabaja con archivos binarios (imágenes, audio, ZIP, ejecutables) o cuando se necesitan bytes crudos sin decodificación de caracteres.
5. **¿Qué ventaja proporciona `BufferedReader`?** Permite leer texto en bloques con mayor eficiencia y facilita la lectura línea por línea mediante `readLine()`.
6. **¿Qué devuelve `readLine()` cuando termina el archivo?** Devuelve `null`.
7. **¿Por qué los flujos con búfer pueden mejorar el desempeño?** Porque reducen la cantidad de llamadas al sistema operativo al agrupar múltiples operaciones de lectura o escritura en memoria.
8. **¿Qué diferencia existe entre una ruta absoluta y una relativa?** Una ruta absoluta indica la ubicación completa desde la raíz del sistema de archivos; una ruta relativa se resuelve a partir de un directorio base (como el directorio actual de ejecución).
9. **¿Qué representa un objeto `Path`?** Representa una ruta en el sistema de archivos (compuesta por elementos y nombres) de forma abstracta, sin requerir que el archivo o carpeta exista.
10. **¿Cuál es la responsabilidad de la clase `Files`?** Proporcionar métodos estáticos para inspeccionar propiedades y realizar operaciones de archivos y directorios (existencia, tamaño, creación, lectura/escritura, recorrido).
11. **¿Qué hace `Files.exists()`?** Verifica si existe una entrada en el sistema de archivos correspondiente al `Path` dado.
12. **¿Para qué se utiliza `resolve()`?** Para resolver o combinar una ruta hija o relativa a partir de un `Path` base.
13. **¿Qué ventaja proporciona `Files.createDirectories()`?** Crea todas las carpetas intermedias faltantes de una ruta y no falla si el directorio ya existe.
14. **¿Qué es una expresión *glob*?** Es un patrón sencillo con comodines (como `*`, `?` y `[...]`) utilizado para filtrar o hacer coincidir nombres de archivos y rutas.
15. **¿Qué relación existe entre un `Channel` y un `Buffer` en NIO?** El `Channel` es la conexión abierta hacia la fuente o destino de E/S, y el `Buffer` es el contenedor de memoria donde se leen o preparan los datos transferidos por el canal.
16. **¿Qué mecanismo utilizaría para procesar un archivo de texto línea por línea?** `BufferedReader` (por ejemplo, creado con `Files.newBufferedReader(...)` o envolviendo un `FileReader`).
17. **¿Qué mecanismo utilizaría para copiar una imagen?** Flujos de bytes (`FileInputStream` y `FileOutputStream`) o `Files.copy(...)`.
18. **¿Qué mecanismos de E/S fueron necesarios en el sistema de incidencias?** `Path` y `Files` (comprobación de existencia, metadatos, `createDirectories`, `newBufferedReader`, `newBufferedWriter` y `newDirectoryStream`), `BufferedReader` para leer líneas, `PrintWriter` para redactar los reportes y `PathMatcher` (`glob:*.txt`) en el reto adicional.