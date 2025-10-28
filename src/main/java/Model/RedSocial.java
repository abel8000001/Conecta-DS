package Model;

import com.google.gson.*;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Objects;

public class RedSocial {

    private static final Logger log = LogManager.getLogger(RedSocial.class);
    public static HashMap<Integer, Perfil> usuarios;

    // Crear un nuevo perfil en la red
    public void crearPerfil(Perfil perfil) {
        try {
            if (perfil == null) {
                System.out.println("Perfil inválido, no se puede crear.");
                log.error("Intento de crear perfil nulo.");
                return;
            }
            if (usuarios == null) {
                usuarios = new HashMap<>();
                log.info("Mapa de usuarios inicializado.");
            }
            if (perfil.getId() <= 0) {
                System.out.println("ID de perfil inválido.");
                log.error("ID de perfil inválido: " + perfil.getId());
                return;
            }

            usuarios.put(perfil.getId(), perfil);
            log.info("Perfil creado exitosamente: " + perfil.getNombre() + " (ID: " + perfil.getId() + ")");
            guardarPerfilesEnArchivo();

        } catch (Exception e) {
            System.out.println("Error al crear perfil: " + e.getMessage());
            log.error("Error al crear perfil", e);
        }
    }

    // Buscar un perfil por su ID
    public static Perfil buscarPerfil(int id) {
        try {
            if (usuarios == null || usuarios.isEmpty()) {
                System.out.println("No hay usuarios registrados.");
                log.error("Intento de búsqueda sin usuarios cargados.");
                return null;
            }
            if (id <= 0) {
                System.out.println("ID inválido.");
                log.error("ID inválido al buscar perfil: " + id);
                return null;
            }
            log.info("Buscando perfil con ID: " + id);
            return usuarios.get(id);
        } catch (Exception e) {
            System.out.println("Error al buscar perfil: " + e.getMessage());
            log.error("Error al buscar perfil", e);
            return null;
        }
    }

    // Eliminar un perfil por su ID
    public void eliminarPerfil(int id) {
        try {
            if (usuarios == null || usuarios.isEmpty()) {
                System.out.println("No hay usuarios para eliminar.");
                log.error("Intento de eliminar perfil sin usuarios cargados.");
                return;
            }
            if (!usuarios.containsKey(id)) {
                System.out.println("No existe el perfil con ID: " + id);
                log.error("Intento de eliminar perfil inexistente con ID: " + id);
                return;
            }

            usuarios.remove(id);
            System.out.println("Perfil con ID " + id + " eliminado correctamente.");
            log.info("Perfil eliminado exitosamente con ID: " + id);

        } catch (Exception e) {
            System.out.println("Error al eliminar perfil: " + e.getMessage());
            log.error("Error al eliminar perfil", e);
        }
    }

    // Generar lazo de amistad entre dos usuarios
    public void generarLazoAmistad(int id1, int id2, int calidad) {
        try {
            if (id1 <= 0 || id2 <= 0) {
                System.out.println("IDs inválidos para generar lazo de amistad.");
                log.error("IDs inválidos: " + id1 + ", " + id2);
                return;
            }
            if (calidad < 0) {
                System.out.println("Calidad de amistad inválida.");
                log.error("Calidad de amistad negativa: " + calidad);
                return;
            }

            Perfil perfil1 = buscarPerfil(id1);
            Perfil perfil2 = buscarPerfil(id2);

            if (perfil1 != null && perfil2 != null) {
                perfil1.agregarAmigo(id2, calidad);
                perfil2.agregarAmigo(id1, calidad);
                System.out.println("Lazo de amistad generado entre " + perfil1.getNombre() + " y " + perfil2.getNombre());
                log.info("Lazo de amistad creado entre ID " + id1 + " y ID " + id2 + " con calidad " + calidad);
            } else {
                System.out.println("Uno o ambos perfiles no existen.");
                log.error("No se pudo generar lazo: uno o ambos perfiles no existen.");
            }

        } catch (Exception e) {
            System.out.println("Error al generar lazo de amistad: " + e.getMessage());
            log.error("Error al generar lazo de amistad", e);
        }
    }

    // Guardar los perfiles actuales en un archivo JSON
    public void guardarPerfilesEnArchivo() {
        try {
            if (usuarios == null || usuarios.isEmpty()) {
                System.out.println("No hay perfiles para guardar.");
                log.error("Intento de guardar sin perfiles cargados.");
                return;
            }

            String rutaArchivo = "perfiles.json";
            Gson gson = new Gson();
            List<Perfil> listaPerfiles = List.copyOf(usuarios.values());

            try (FileWriter escritor = new FileWriter(rutaArchivo)) {
                gson.toJson(listaPerfiles, escritor);
            }

            System.out.println("Perfiles guardados exitosamente en: " + rutaArchivo);
            log.info("Perfiles guardados exitosamente en archivo: " + rutaArchivo);

        } catch (IOException e) {
            System.out.println("Error de escritura en el archivo: " + e.getMessage());
            log.error("Error de escritura en archivo", e);
        } catch (Exception e) {
            System.out.println("Error al guardar los perfiles: " + e.getMessage());
            log.error("Error general al guardar perfiles", e);
        }
    }

    // Cargar los perfiles desde el archivo JSON
    public void cargarPerfilesDelArchivo() {
        Reader lector = null;
        try {
            if (usuarios == null) {
                usuarios = new HashMap<>();
                log.info("Mapa de usuarios inicializado.");
            } else {
                usuarios.clear();
                log.info("Mapa de usuarios limpiado antes de cargar.");
            }

            log.info("Intentando cargar archivo perfiles.json...");
            InputStream is = RedSocial.class.getResourceAsStream("/perfiles.json");
            if (is != null) {
                lector = new InputStreamReader(is, StandardCharsets.UTF_8);
                log.info("Archivo encontrado en classpath.");
            } else {
                File archivo = new File("src/main/resources/perfiles.json");
                if (!archivo.exists()) {
                    System.out.println("Archivo perfiles.json no encontrado.");
                    log.error("Archivo perfiles.json no encontrado en recursos.");
                    return;
                }
                lector = new FileReader(archivo);
            }

            JsonElement raiz = JsonParser.parseReader(lector);
            if (raiz == null || !raiz.isJsonArray()) {
                System.out.println("Formato JSON incorrecto: se esperaba un arreglo.");
                log.error("Formato JSON incorrecto: no es un arreglo.");
                return;
            }

            JsonArray arreglo = raiz.getAsJsonArray();
            log.info("Iniciando carga de perfiles desde JSON...");

            // Crear perfiles básicos
            for (JsonElement elemento : arreglo) {
                try {
                    JsonObject obj = elemento.getAsJsonObject();
                    int id = obj.get("id").getAsInt();
                    String nombre = obj.has("nombre") ? obj.get("nombre").getAsString() : "Sin nombre";
                    int edad = obj.has("edad") ? obj.get("edad").getAsInt() : 0;
                    String genero = obj.has("genero") ? obj.get("genero").getAsString() : "No especificado";

                    Perfil perfil = new Perfil(id, nombre, edad, genero);
                    usuarios.put(perfil.getId(), perfil);
                    log.info("Perfil cargado: " + nombre + " (ID: " + id + ")");

                } catch (Exception e) {
                    System.out.println("Error al procesar un perfil del JSON: " + e.getMessage());
                    log.error("Error al procesar perfil del JSON", e);
                }
            }

            // Añadir relaciones de amistad
            for (JsonElement elemento : arreglo) {
                JsonObject obj = elemento.getAsJsonObject();
                int id = obj.get("id").getAsInt();
                Perfil perfil = usuarios.get(id);
                if (perfil == null) continue;

                if (obj.has("amigos") && obj.get("amigos").isJsonObject()) {
                    JsonObject amigosObj = obj.get("amigos").getAsJsonObject();
                    for (var entry : amigosObj.entrySet()) {
                        try {
                            String key = entry.getKey().replaceAll("\\D+", "");
                            if (key.isEmpty()) continue;
                            int idAmigo = Integer.parseInt(key);
                            int calidad = entry.getValue().getAsInt();
                            perfil.getAmigos().put(idAmigo, calidad);
                            log.info("Amistad añadida entre " + id + " y " + idAmigo);
                        } catch (NumberFormatException ignored) {
                        } catch (Exception e) {
                            System.out.println("Error al agregar amistad: " + e.getMessage());
                            log.error("Error al agregar amistad", e);
                        }
                    }
                }
            }

            // Construir los árboles de unión
            int tam = Math.max(1, usuarios.size() + 1);
            for (Perfil p : usuarios.values()) {
                p.construirArbol(tam);
            }

            System.out.println("Perfiles cargados exitosamente desde perfiles.json.");
            log.info("Perfiles cargados exitosamente desde archivo JSON.");

        } catch (FileNotFoundException e) {
            System.out.println("Archivo de perfiles no encontrado: " + e.getMessage());
            log.error("Archivo de perfiles no encontrado", e);
        } catch (Exception e) {
            System.out.println("Error al cargar los perfiles: " + e.getMessage());
            log.error("Error general al cargar perfiles", e);
        } finally {
            if (lector != null) {
                try {
                    lector.close();
                    log.info("Lector de archivo cerrado correctamente.");
                } catch (Exception ignored) {
                    log.error("Error al cerrar lector de archivo.");
                }
            }
        }
    }

    @Override
    public String toString() {
        return "RedSocial{" +
                "usuarios=" + usuarios +
                '}';
    }

    @Override
    public boolean equals(Object obj) {
        return this == obj || obj instanceof RedSocial;
    }

    @Override
    public int hashCode() {
        return Objects.hash(usuarios);
    }
}
