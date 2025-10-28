package Model;

import Service.WeightedQuickUnionUF;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import java.util.HashMap;

public class Perfil {

    private static final Logger log = LogManager.getLogger(Perfil.class);

    private int id;
    private String nombre;
    private int edad;
    private String genero;
    private HashMap<Integer, Integer> amigos;
    private WeightedQuickUnionUF arbol;

    // Constructor
    public Perfil(int id, String nombre, int edad, String genero) {
        try {
            log.info("Creando nuevo perfil con ID={}, nombre={}, edad={}, genero={}", id, nombre, edad, genero);

            if (id <= 0) {
                System.out.println("ID inválido al crear perfil.");
                log.error("Intento de crear perfil con ID inválido: {}", id);
                this.id = -1;
            } else {
                this.id = id;
            }

            this.nombre = (nombre != null && !nombre.isEmpty()) ? nombre : "Desconocido";
            this.edad = (edad >= 0 && edad <= 120) ? edad : 0;
            this.genero = (genero != null && !genero.isEmpty()) ? genero : "No especificado";
            this.amigos = new HashMap<>();
            this.arbol = new WeightedQuickUnionUF(100);

            log.info("Perfil creado correctamente: {}", this.nombre);

        } catch (Exception e) {
            System.out.println("Error al crear perfil: " + e.getMessage());
            log.error("Error al crear perfil con ID {}: {}", id, e.getMessage(), e);
        }
    }

    // Función para agregar un amigo con su nivel de calidad
    public void agregarAmigo(int idAmigo, int calidad) {
        try {
            log.info("Agregando amigo ID={} con calidad={} al perfil ID={}", idAmigo, calidad, this.id);

            if (idAmigo <= 0) {
                System.out.println("ID de amigo inválido.");
                log.error("ID de amigo inválido al agregar: {}", idAmigo);
                return;
            }
            if (calidad < 0) {
                System.out.println("La calidad de amistad no puede ser negativa.");
                log.error("Calidad negativa detectada: {}", calidad);
                return;
            }
            if (amigos == null) {
                amigos = new HashMap<>();
                log.info("Mapa de amigos estaba nulo. Se inicializó nuevamente.");
            }
            amigos.put(idAmigo, calidad);

            if (arbol == null) {
                arbol = new WeightedQuickUnionUF(100);
                log.info("Árbol de unión reinicializado para el perfil ID={}", this.id);
            }
            arbol.union(this.id, idAmigo, calidad);
            log.info("Amigo agregado correctamente: {} -> {} (calidad={})", this.id, idAmigo, calidad);

        } catch (Exception e) {
            System.out.println("Error al agregar amigo: " + e.getMessage());
            log.error("Error al agregar amigo ID {} a perfil {}: {}", idAmigo, this.id, e.getMessage(), e);
        }
    }

    // Función para obtener la calidad de amistad con otro usuario
    public int obtenerCalidadAmistad(int idAmigo) {
        try {
            if (amigos == null || amigos.isEmpty()) {
                log.info("El usuario ID={} no tiene amigos registrados.", this.id);
                return 0;
            }
            int calidad = amigos.getOrDefault(idAmigo, 0);
            log.info("Calidad de amistad entre {} y {}: {}", this.id, idAmigo, calidad);
            return calidad;
        } catch (Exception e) {
            System.out.println("Error al obtener calidad de amistad: " + e.getMessage());
            log.error("Error al obtener calidad de amistad para ID {} -> {}: {}", this.id, idAmigo, e.getMessage(), e);
            return -1;
        }
    }

    // Construir el árbol de unión a partir del HashMap de amigos
    public void construirArbol(int size) {
        try {
            log.info("Construyendo árbol de unión para perfil ID={} con tamaño={}", this.id, size);

            if (size <= 0) {
                System.out.println("Tamaño de red inválido.");
                log.error("Tamaño de red inválido: {}", size);
                return;
            }

            if (amigos == null || amigos.isEmpty()) {
                System.out.println("No hay amigos para construir el árbol.");
                log.info("No hay amigos en el perfil ID={} para construir el árbol.", this.id);
                return;
            }

            this.arbol = new WeightedQuickUnionUF(size);

            for (var entry : amigos.entrySet()) {
                try {
                    int friendId = entry.getKey();
                    int calidad = entry.getValue() != null ? entry.getValue() : 0;
                    if (friendId > 0) {
                        arbol.union(this.id, friendId, calidad);
                    }
                } catch (NumberFormatException ignored) {
                    log.error("ID de amigo inválido encontrado en el perfil {}", this.id);
                }
            }

            log.info("Árbol construido correctamente para el perfil ID={}", this.id);

        } catch (Exception e) {
            System.out.println("Error al construir el árbol: " + e.getMessage());
            log.error("Error al construir árbol del perfil {}: {}", this.id, e.getMessage(), e);
        }
    }

    // Getters y Setters
    public int getId() {
        try {
            return id;
        } catch (Exception e) {
            log.error("Error al obtener ID del perfil: {}", e.getMessage(), e);
            return -1;
        }
    }

    public void setId(int id) {
        try {
            if (id > 0) {
                this.id = id;
                log.info("ID actualizado correctamente a {}", id);
            } else {
                System.out.println("ID inválido.");
                log.error("Intento de establecer ID inválido: {}", id);
            }
        } catch (Exception e) {
            System.out.println("Error al establecer ID: " + e.getMessage());
            log.error("Error al establecer ID: {}", e.getMessage(), e);
        }
    }

    public String getNombre() {
        try {
            return nombre != null ? nombre : "";
        } catch (Exception e) {
            log.error("Error al obtener nombre del perfil: {}", e.getMessage(), e);
            return "";
        }
    }

    public void setNombre(String nombre) {
        try {
            if (nombre != null && !nombre.isEmpty()) {
                this.nombre = nombre;
                log.info("Nombre actualizado correctamente: {}", nombre);
            } else {
                System.out.println("Nombre inválido.");
                log.error("Intento de establecer nombre inválido (vacío o nulo).");
            }
        } catch (Exception e) {
            System.out.println("Error al establecer nombre: " + e.getMessage());
            log.error("Error al establecer nombre: {}", e.getMessage(), e);
        }
    }

    public int getEdad() {
        try {
            return edad;
        } catch (Exception e) {
            log.error("Error al obtener edad del perfil: {}", e.getMessage(), e);
            return -1;
        }
    }

    public void setEdad(int edad) {
        try {
            if (edad >= 0 && edad <= 120) {
                this.edad = edad;
                log.info("Edad actualizada correctamente a {}", edad);
            } else {
                System.out.println("Edad inválida.");
                log.error("Intento de establecer edad inválida: {}", edad);
            }
        } catch (Exception e) {
            System.out.println("Error al establecer edad: " + e.getMessage());
            log.error("Error al establecer edad: {}", e.getMessage(), e);
        }
    }

    public String getGenero() {
        try {
            return genero != null ? genero : "No especificado";
        } catch (Exception e) {
            log.error("Error al obtener género del perfil: {}", e.getMessage(), e);
            return "No especificado";
        }
    }

    public void setGenero(String genero) {
        try {
            if (genero != null && !genero.isEmpty()) {
                this.genero = genero;
                log.info("Género actualizado correctamente: {}", genero);
            } else {
                System.out.println("Género inválido.");
                log.error("Intento de establecer género inválido (vacío o nulo).");
            }
        } catch (Exception e) {
            System.out.println("Error al establecer género: " + e.getMessage());
            log.error("Error al establecer género: {}", e.getMessage(), e);
        }
    }

    public HashMap<Integer, Integer> getAmigos() {
        try {
            if (amigos == null) {
                amigos = new HashMap<>();
                log.info("Mapa de amigos estaba nulo. Se creó una nueva instancia.");
            }
            return amigos;
        } catch (Exception e) {
            log.error("Error al obtener lista de amigos: {}", e.getMessage(), e);
            return new HashMap<>();
        }
    }

    public void setAmigos(HashMap<Integer, Integer> amigos) {
        try {
            if (amigos != null) {
                this.amigos = amigos;
                log.info("Lista de amigos actualizada correctamente. Total amigos: {}", amigos.size());
            } else {
                System.out.println("Lista de amigos inválida.");
                log.error("Intento de establecer lista de amigos nula.");
            }
        } catch (Exception e) {
            System.out.println("Error al establecer amigos: " + e.getMessage());
            log.error("Error al establecer lista de amigos: {}", e.getMessage(), e);
        }
    }

    @Override
    public String toString() {
        try {
            return "Perfil{" +
                    "id=" + id +
                    ", nombre='" + nombre + '\'' +
                    ", edad=" + edad +
                    ", genero='" + genero + '\'' +
                    ", amigos=" + amigos +
                    '}';
        } catch (Exception e) {
            log.error("Error al generar cadena toString(): {}", e.getMessage(), e);
            return "Perfil{Error al generar cadena}";
        }
    }

    @Override
    public boolean equals(Object obj) {
        try {
            if (this == obj) return true;
            if (obj == null || getClass() != obj.getClass()) return false;
            Perfil perfil = (Perfil) obj;
            return id == perfil.id;
        } catch (Exception e) {
            log.error("Error en equals(): {}", e.getMessage(), e);
            return false;
        }
    }

    @Override
    public int hashCode() {
        try {
            return Integer.hashCode(id);
        } catch (Exception e) {
            log.error("Error en hashCode(): {}", e.getMessage(), e);
            return 0;
        }
    }
}
