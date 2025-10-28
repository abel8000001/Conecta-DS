package Model;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import java.util.*;

public class MotorSugerencias {

    private static final Logger log = LogManager.getLogger(MotorSugerencias.class);

    // Sugerir amigos sin filtros
    public List<Perfil> sugerirAmigos(int userID) {
        try {
            log.info("Iniciando sugerirAmigos (sin filtros) para userID: {}", userID);
            if (userID <= 0) {
                System.out.println("ID de usuario inválido.");
                log.error("ID de usuario inválido: {}", userID);
                return new ArrayList<>();
            }
            List<Perfil> resultado = generarSugerencias(userID, null, 0, 0, false, false);
            log.info("Sugerencias generadas correctamente (sin filtros) para userID: {}", userID);
            return resultado;
        } catch (Exception e) {
            System.out.println("Error en sugerirAmigos (sin filtros): " + e.getMessage());
            log.error("Error en sugerirAmigos (sin filtros) para userID {}: {}", userID, e.getMessage(), e);
            return new ArrayList<>();
        }
    }

    // Sugerir amigos filtrando por género
    public List<Perfil> sugerirAmigos(int userID, String filtroGenero) {
        try {
            log.info("Iniciando sugerirAmigos (género) para userID: {}, filtroGenero: {}", userID, filtroGenero);
            if (userID <= 0) {
                System.out.println("ID de usuario inválido.");
                log.error("ID de usuario inválido: {}", userID);
                return new ArrayList<>();
            }
            if (filtroGenero == null || filtroGenero.isEmpty()) {
                System.out.println("Género inválido para filtrar.");
                log.error("Género inválido recibido: {}", filtroGenero);
                return new ArrayList<>();
            }
            List<Perfil> resultado = generarSugerencias(userID, filtroGenero, 0, 0, true, false);
            log.info("Sugerencias generadas correctamente (género) para userID: {}", userID);
            return resultado;
        } catch (Exception e) {
            System.out.println("Error en sugerirAmigos (género): " + e.getMessage());
            log.error("Error en sugerirAmigos (género) para userID {}: {}", userID, e.getMessage(), e);
            return new ArrayList<>();
        }
    }

    // Sugerir amigos filtrando por edad
    public List<Perfil> sugerirAmigos(int userID, int edadMin, int edadMax) {
        try {
            log.info("Iniciando sugerirAmigos (edad) para userID: {}, edadMin: {}, edadMax: {}", userID, edadMin, edadMax);
            if (userID <= 0) {
                System.out.println("ID de usuario inválido.");
                log.error("ID de usuario inválido: {}", userID);
                return new ArrayList<>();
            }
            if (edadMin < 0 || edadMax < 0 || edadMin > edadMax) {
                System.out.println("Rango de edad inválido.");
                log.error("Rango de edad inválido recibido: edadMin={}, edadMax={}", edadMin, edadMax);
                return new ArrayList<>();
            }
            List<Perfil> resultado = generarSugerencias(userID, null, edadMin, edadMax, false, true);
            log.info("Sugerencias generadas correctamente (edad) para userID: {}", userID);
            return resultado;
        } catch (Exception e) {
            System.out.println("Error en sugerirAmigos (edad): " + e.getMessage());
            log.error("Error en sugerirAmigos (edad) para userID {}: {}", userID, e.getMessage(), e);
            return new ArrayList<>();
        }
    }

    // Sugerir amigos filtrando por género y edad
    public List<Perfil> sugerirAmigos(int userID, String filtroGenero, int edadMin, int edadMax) {
        try {
            log.info("Iniciando sugerirAmigos (género y edad) para userID: {}, filtroGenero: {}, edadMin: {}, edadMax: {}", userID, filtroGenero, edadMin, edadMax);
            if (userID <= 0) {
                System.out.println("ID de usuario inválido.");
                log.error("ID de usuario inválido: {}", userID);
                return new ArrayList<>();
            }
            if (filtroGenero == null || filtroGenero.isEmpty()) {
                System.out.println("Género inválido para filtrar.");
                log.error("Género inválido recibido: {}", filtroGenero);
                return new ArrayList<>();
            }
            if (edadMin < 0 || edadMax < 0 || edadMin > edadMax) {
                System.out.println("Rango de edad inválido.");
                log.error("Rango de edad inválido recibido: edadMin={}, edadMax={}", edadMin, edadMax);
                return new ArrayList<>();
            }
            List<Perfil> resultado = generarSugerencias(userID, filtroGenero, edadMin, edadMax, true, true);
            log.info("Sugerencias generadas correctamente (género y edad) para userID: {}", userID);
            return resultado;
        } catch (Exception e) {
            System.out.println("Error en sugerirAmigos (género y edad): " + e.getMessage());
            log.error("Error en sugerirAmigos (género y edad) para userID {}: {}", userID, e.getMessage(), e);
            return new ArrayList<>();
        }
    }

    // Método central que genera las sugerencias (amigos de amigos)
    private List<Perfil> generarSugerencias(int userID, String filtroGenero, int edadMin, int edadMax,
                                            boolean filtrarGenero, boolean filtrarEdad) {
        try {
            log.info("Generando sugerencias para userID: {}", userID);
            Perfil usuario = RedSocial.buscarPerfil(userID);
            if (usuario == null) {
                System.out.println("Usuario no encontrado: " + userID);
                log.error("Usuario no encontrado: {}", userID);
                return new ArrayList<>();
            }

            PriorityQueue<PerfilPrioridad> cola = new PriorityQueue<>(
                    (a, b) -> Integer.compare(b.prioridad, a.prioridad)
            );

            HashMap<Integer, Integer> amigosDirectos = usuario.getAmigos();
            if (amigosDirectos == null || amigosDirectos.isEmpty()) {
                System.out.println("El usuario no tiene amigos registrados.");
                log.info("El usuario {} no tiene amigos registrados.", userID);
                return new ArrayList<>();
            }

            for (int idAmigo : amigosDirectos.keySet()) {
                Perfil amigo = RedSocial.buscarPerfil(idAmigo);
                if (amigo == null) continue;

                int calidad = amigosDirectos.get(idAmigo);
                for (int idAmigoDeAmigo : amigo.getAmigos().keySet()) {
                    if (idAmigoDeAmigo == userID) continue;
                    if (amigosDirectos.containsKey(idAmigoDeAmigo)) continue;

                    Perfil posible = RedSocial.buscarPerfil(idAmigoDeAmigo);
                    if (posible == null) continue;

                    if (filtrarGenero && !posible.getGenero().equalsIgnoreCase(filtroGenero)) continue;
                    if (filtrarEdad && (posible.getEdad() < edadMin || posible.getEdad() > edadMax)) continue;

                    cola.add(new PerfilPrioridad(posible, calidad));
                }
            }

            List<Perfil> sugerencias = new ArrayList<>();
            while (!cola.isEmpty()) {
                PerfilPrioridad p = cola.poll();
                if (p != null && p.perfil != null && !sugerencias.contains(p.perfil)) {
                    sugerencias.add(p.perfil);
                }
            }

            log.info("Se generaron {} sugerencias para userID {}", sugerencias.size(), userID);
            return sugerencias;

        } catch (Exception e) {
            System.out.println("Error al generar sugerencias: " + e.getMessage());
            log.error("Error al generar sugerencias para userID {}: {}", userID, e.getMessage(), e);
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

    @Override
    public String toString() {
        return "MotorSugerencias{}";
    }

    @Override
    public boolean equals(Object obj) {
        return this == obj || obj instanceof MotorSugerencias;
    }

    @Override
    public int hashCode() {
        return Objects.hash("MotorSugerencias");
    }
}
