package Model;

import java.util.*;

public class MotorSugerencias {

    // Sugerir amigos sin filtros
    public List<Perfil> sugerirAmigos(int userID) {
        return generarSugerencias(userID, null, 0, 0, false, false);
    }

    // Sugerir amigos filtrando por género
    public List<Perfil> sugerirAmigos(int userID, String filtroGenero) {
        return generarSugerencias(userID, filtroGenero, 0, 0, true, false);
    }

    // Sugerir amigos filtrando por edad
    public List<Perfil> sugerirAmigos(int userID, int edadMin, int edadMax) {
        return generarSugerencias(userID, null, edadMin, edadMax, false, true);
    }

    // Sugerir amigos filtrando por género y edad
    public List<Perfil> sugerirAmigos(int userID, String filtroGenero, int edadMin, int edadMax) {
        return generarSugerencias(userID, filtroGenero, edadMin, edadMax, true, true);
    }

    // Método central que genera las sugerencias (amigos de amigos)
    private List<Perfil> generarSugerencias(int userID, String filtroGenero, int edadMin, int edadMax,
                                            boolean filtrarGenero, boolean filtrarEdad) {
        try {
            Perfil usuario = RedSocial.buscarPerfil(userID);
            if (usuario == null) {
                System.out.println("Usuario no encontrado: " + userID);
                return new ArrayList<>();
            }

            // Cola de prioridad donde la prioridad = calidad de amistad con el amigo directo
            PriorityQueue<PerfilPrioridad> cola = new PriorityQueue<>(
                    (a, b) -> Integer.compare(b.prioridad, a.prioridad) // Mayor calidad primero
            );

            HashMap<Integer, Integer> amigosDirectos = usuario.getAmigos();

            // Recorrer los amigos del usuario
            for (int idAmigo : amigosDirectos.keySet()) {
                Perfil amigo = RedSocial.buscarPerfil(idAmigo);
                if (amigo == null) continue;

                // Calidad (valor del HashMap) de amistad con el amigo directo
                int calidad = amigosDirectos.get(idAmigo);

                // Buscar los amigos del amigo (amigos de mis amigos)
                for (int idAmigoDeAmigo : amigo.getAmigos().keySet()) {
                    if (idAmigoDeAmigo == userID) continue; // no sugerirse a sí mismo
                    if (amigosDirectos.containsKey(idAmigoDeAmigo)) continue; // no sugerir amigos ya existentes

                    Perfil posible = RedSocial.buscarPerfil(idAmigoDeAmigo);
                    if (posible == null) continue;

                    // Aplicar filtros
                    if (filtrarGenero && !posible.getGenero().equalsIgnoreCase(filtroGenero)) continue;
                    if (filtrarEdad && (posible.getEdad() < edadMin || posible.getEdad() > edadMax)) continue;

                    // Agregar a la cola con prioridad = calidad(X, A)
                    cola.add(new PerfilPrioridad(posible, calidad));
                }
            }

            // Extraer resultados ordenados
            List<Perfil> sugerencias = new ArrayList<>();
            while (!cola.isEmpty()) {
                PerfilPrioridad p = cola.poll();
                if (!sugerencias.contains(p.perfil)) {
                    sugerencias.add(p.perfil);
                }
            }

            return sugerencias;

        } catch (Exception e) {
            System.out.println("Error al generar sugerencias: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    // Clase interna para manejar perfiles con prioridad
    private static class PerfilPrioridad {
        Perfil perfil;
        int prioridad;

        PerfilPrioridad(Perfil perfil, int prioridad) {
            this.perfil = perfil;
            this.prioridad = prioridad;
        }
    }
}
