import Model.Perfil;
import Model.RedSocial;
import Model.MotorSugerencias;
import Service.GraphVisualizer;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.*;

public class Main {

    private static final Logger log = LogManager.getLogger(Main.class);

    public static void main(String[] args) {
        try {
            log.info("Inicio del programa principal: cargando perfiles...");
            System.out.println("Iniciando carga de perfiles...");

            // Inicializar estructura de usuarios
            RedSocial.usuarios = new HashMap<>();
            RedSocial red = new RedSocial();
            red.cargarPerfilesDelArchivo();
            log.info("Perfiles cargados desde archivo JSON.");

            // Validar carga de perfiles
            if (RedSocial.usuarios == null || RedSocial.usuarios.isEmpty()) {
                log.error("No se cargaron perfiles desde el archivo.");
                System.out.println("No se cargaron perfiles — revise perfiles.json");
                return;
            }

            // Construir mapeo compacto id -> posición (0..m-1)
            List<Integer> listaIds = new ArrayList<>(RedSocial.usuarios.keySet());
            if (listaIds.isEmpty()) {
                log.error("No hay IDs de usuarios válidos después de cargar los perfiles.");
                System.out.println("No hay IDs de usuarios válidos.");
                return;
            }

            Collections.sort(listaIds);
            int m = listaIds.size();
            Map<Integer, Integer> idAPos = new HashMap<>();
            List<String> etiquetas = new ArrayList<>();
            log.info("Construyendo mapeo de IDs de usuarios...");

            for (int i = 0; i < listaIds.size(); i++) {
                int id = listaIds.get(i);
                Perfil p = RedSocial.usuarios.get(id);
                if (p == null) continue;
                idAPos.put(id, i);
                etiquetas.add(String.valueOf(p.getId()));
            }

            // Construir lista deduplicada de aristas
            log.info("Construyendo lista de aristas del grafo...");
            Set<String> visto = new HashSet<>();
            List<GraphVisualizer.Edge> aristas = new ArrayList<>();

            for (Perfil p : RedSocial.usuarios.values()) {
                if (p == null) continue;
                int idPerfil = p.getId();
                Integer posP = idAPos.get(idPerfil);
                if (posP == null) continue;

                for (Map.Entry<Integer, Integer> entrada : p.getAmigos().entrySet()) {
                    if (entrada == null) continue;
                    int idAmigo = entrada.getKey();
                    Integer posF = idAPos.get(idAmigo);
                    if (posF == null) continue;

                    int peso = entrada.getValue() != null ? entrada.getValue() : 1;
                    int a = Math.min(posP, posF);
                    int b = Math.max(posP, posF);
                    String clave = a + "-" + b;

                    if (!visto.contains(clave)) {
                        visto.add(clave);
                        aristas.add(new GraphVisualizer.Edge(a, b, Math.max(1, peso)));
                    }
                }
            }

            System.out.println("Perfiles cargados: " + RedSocial.usuarios.size());
            log.info("Perfiles cargados exitosamente: " + RedSocial.usuarios.size());

            // Elegir un usuario de ejemplo
            Optional<Integer> cualquiera = RedSocial.usuarios.keySet().stream().findFirst();
            if (cualquiera.isEmpty()) {
                log.error("No hay perfiles disponibles para mostrar sugerencias.");
                System.out.println("No hay perfiles disponibles para mostrar.");
                return;
            }

            int usuarioEjemplo = cualquiera.get();
            Perfil usuario = RedSocial.buscarPerfil(usuarioEjemplo);

            if (usuario == null) {
                log.error("No se encontró el perfil del usuario con ID " + usuarioEjemplo);
                System.out.println("No se encontró el perfil del usuario.");
                return;
            }

            log.info("Generando sugerencias para el usuario: " + usuario.getNombre() + " (id=" + usuario.getId() + ")");
            System.out.println("Mostrando sugerencias para usuario: " + usuario.getNombre() + " (id=" + usuario.getId() + ")");

            MotorSugerencias ms = new MotorSugerencias();
            List<Perfil> sugerencias = ms.sugerirAmigos(usuarioEjemplo);

            if (sugerencias == null || sugerencias.isEmpty()) {
                log.info("No hay sugerencias disponibles para el usuario: " + usuario.getNombre());
                System.out.println("No hay sugerencias disponibles para este usuario.");
            } else {
                log.info("Sugerencias generadas correctamente para " + usuario.getNombre() + ": " + sugerencias.size() + " resultados.");
                System.out.println("Sugerencias (ordenadas por prioridad):");
                for (Perfil s : sugerencias) {
                    if (s == null) continue;
                    System.out.printf(" - %s (id=%d) edad=%d genero=%s\n",
                            s.getNombre(), s.getId(), s.getEdad(), s.getGenero());
                }
            }

            // Mostrar el grafo de la red
            log.info("Iniciando visualización del grafo completo de la red...");
            System.out.println("Abriendo ventana con el grafo real de la red (todos los lazos)...");
            if (aristas.isEmpty()) {
                log.info("No hay conexiones para mostrar en el grafo.");
                System.out.println("No hay conexiones que mostrar en el grafo.");
                return;
            }

            GraphVisualizer gv = new GraphVisualizer(m, aristas, etiquetas);
            gv.showWindow();
            log.info("Visualización del grafo completada.");

        } catch (Exception e) {
            log.error("Error crítico en la ejecución del programa principal: " + e.getMessage(), e);
            System.out.println("Error");
        }
    }
}
