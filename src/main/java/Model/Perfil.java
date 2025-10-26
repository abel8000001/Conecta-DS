package Model;

import Service.WeightedQuickUnionUF;

import java.util.HashMap;

public class Perfil {
    private int id;
    private String nombre;
    private int edad;
    private String genero;
    private HashMap<Integer, Integer> amigos;
    private WeightedQuickUnionUF arbol;

    public Perfil(int id, String nombre, int edad, String genero) {
        this.id = id;
        this.nombre = nombre;
        this.edad = edad;
        this.genero = genero;
        this.amigos = new HashMap<>();
        this.arbol = new WeightedQuickUnionUF(100);
    }

    // Función para agregar un amigo con su nivel de calidad
    public void agregarAmigo(int idAmigo, int calidad) {
        try {
            amigos.put(idAmigo, calidad);
            arbol.union(this.id, idAmigo, calidad);
        } catch (Exception e) {
            System.out.println("Error al agregar amigo: " + e.getMessage());
        }
    }

    // Función para obtener la calidad de amistad con otro usuario
    public int obtenerCalidadAmistad(int idAmigo) {
        try {
            return amigos.getOrDefault(idAmigo, 0);
        } catch (Exception e) {
            return 0;
        }
    }

    // Construir el árbol de unión a partir del HashMap de amigos
    public void construirArbol(int size) {
        this.arbol = new WeightedQuickUnionUF(size);

        for (var entry : amigos.entrySet()) {
            try {
                int friendId = entry.getKey();
                int calidad = entry.getValue() != null ? entry.getValue() : 0;
                arbol.union(this.id, friendId, calidad);
            } catch (NumberFormatException ignored) {
                // skip non-integer friend ids
            }
        }
    }

    // Getters y Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public int getEdad() { return edad; }
    public void setEdad(int edad) { this.edad = edad; }

    public String getGenero() { return genero; }
    public void setGenero(String genero) { this.genero = genero; }

    public HashMap<Integer, Integer> getAmigos() { return amigos; }
    public void setAmigos(HashMap<Integer, Integer> amigos) { this.amigos = amigos; }
}
