package Model;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;

public class RedSocial {

    public static HashMap<Integer, Perfil> usuarios;

    public void crearPerfil(Perfil perfil) {
        usuarios.put(perfil.getId(), perfil);

        guardarPerfilesEnArchivo();
    }

    public static Perfil buscarPerfil(int id) {
        return usuarios.get(id);
    }

    public void eliminarPerfil(int id) {
        usuarios.remove(id);
    }

    public void generarLazoAmistad(int id1, int id2, int calidad) {
        Perfil perfil1 = buscarPerfil(id1);
        Perfil perfil2 = buscarPerfil(id2);

        if (perfil1 != null && perfil2 != null) {
            perfil1.agregarAmigo(id2, calidad);
            perfil2.agregarAmigo(id1, calidad);
        }
    }

    public void guardarPerfilesEnArchivo() {
        try {
            String rutaArchivo = "perfiles.json";

            // Crear instancia de Gson para convertir objetos a JSON
            Gson gson = new Gson();

            // Convertir la tabla hash de usuarios a una lista
            List<Perfil> listaPerfiles = List.copyOf(usuarios.values());

            // Escribir la lista de perfiles en el archivo JSON
            FileWriter escritor = new FileWriter(rutaArchivo);
            gson.toJson(listaPerfiles, escritor);
            escritor.close();

            System.out.println("Perfiles guardados exitosamente en: " + rutaArchivo);

        } catch (Exception e) {
            System.out.println("Error al guardar los perfiles: " + e.getMessage());
        }
    }

    public void cargarPerfilesDelArchivo() {
        // Inicializar mapa si es necesario
        if (usuarios == null) {
            usuarios = new HashMap<>();
        } else {
            usuarios.clear();
        }

        Reader lector = null;
        try {
            // Intentar cargar desde recursos del classpath
            InputStream is = RedSocial.class.getResourceAsStream("/perfiles.json");
            if (is != null) {
                lector = new InputStreamReader(is, StandardCharsets.UTF_8);
            } else {
                // Fallback a ruta del proyecto (útil en desarrollo)
                File f = new File("src/main/resources/perfiles.json");
                lector = new FileReader(f);
            }

            JsonElement raiz = JsonParser.parseReader(lector);
            if (!raiz.isJsonArray()) {
                System.out.println("Formato JSON inesperado: se esperaba un arreglo");
                return;
            }

            JsonArray arreglo = raiz.getAsJsonArray();

            // Primera pasada: crear perfiles con ids y datos básicos
            for (JsonElement je : arreglo) {
                JsonObject obj = je.getAsJsonObject();
                int id = obj.get("id").getAsInt();
                String nombre = obj.has("nombre") ? obj.get("nombre").getAsString() : "";
                int edad = obj.has("edad") ? obj.get("edad").getAsInt() : 0;
                String genero = obj.has("genero") ? obj.get("genero").getAsString() : "";

                Perfil perfil = new Perfil(id, nombre, edad, genero);
                usuarios.put(perfil.getId(), perfil);
            }

            // Segunda pasada: rellenar relaciones de amistad
            for (JsonElement je : arreglo) {
                JsonObject obj = je.getAsJsonObject();
                int id = obj.get("id").getAsInt();
                Perfil perfil = usuarios.get(id);
                if (perfil == null) continue;

                if (obj.has("amigos") && obj.get("amigos").isJsonObject()) {
                    JsonObject amigosObj = obj.get("amigos").getAsJsonObject();
                    for (var entry : amigosObj.entrySet()) {
                        try {
                            String key = entry.getKey();
                            String digits = key.replaceAll("\\D+", "");
                            if (digits.isEmpty()) continue;
                            int idAmigo = Integer.parseInt(digits);
                            int calidad = entry.getValue().getAsInt();
                            // Añadir amistad en el perfil actual (no duplicamos la inversa aquí)
                            perfil.getAmigos().put(idAmigo, calidad);
                        } catch (NumberFormatException ignored) {}
                    }
                }
            }

            // Construir árbol interno para cada perfil con tamaño basado en la cantidad de usuarios
            int tam = Math.max(1, usuarios.size() + 1);
            for (Perfil p : usuarios.values()) {
                p.construirArbol(tam);
            }

            System.out.println("Perfiles cargados exitosamente desde recursos o archivo: perfiles.json");

        } catch (Exception e) {
            System.out.println("Error al cargar los perfiles: " + e.getMessage());
        } finally {
            if (lector != null) {
                try { lector.close(); } catch (Exception ignored) {}
            }
        }
    }

}
