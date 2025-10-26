import Model.Perfil;
import Model.RedSocial;
import Model.MotorSugerencias;
import Service.GraphVisualizer;

import java.util.*;

public class Main {
    public static void main(String[] args) {
        System.out.println("Iniciando carga de perfiles...");

        // Dejar que RedSocial maneje la carga desde perfiles.json
        RedSocial.usuarios = new HashMap<>();
        RedSocial red = new RedSocial();
        red.cargarPerfilesDelArchivo();

        // Verificar que se cargaron perfiles
        if (RedSocial.usuarios == null || RedSocial.usuarios.isEmpty()) {
            System.out.println("No se cargaron perfiles — revise perfiles.json");
            return;
        }

        // Construir un mapeo compacto id -> posición (0..m-1) para la visualización
        List<Integer> listaIds = new ArrayList<>(RedSocial.usuarios.keySet());
        Collections.sort(listaIds);
        int m = listaIds.size();
        Map<Integer, Integer> idAPos = new HashMap<>();
        List<String> etiquetas = new ArrayList<>();
        for (int i = 0; i < listaIds.size(); i++) {
            int id = listaIds.get(i);
            idAPos.put(id, i);
            Perfil p = RedSocial.usuarios.get(id);
            etiquetas.add(p != null ? String.valueOf(p.getId()) : ("" + id));
        }

        // Construir la lista deduplicada de aristas (no dirigidas) usando posiciones compactas
        Set<String> visto = new HashSet<>();
        List<GraphVisualizer.Edge> aristas = new ArrayList<>();
        for (Perfil p : RedSocial.usuarios.values()) {
            int idPerfil = p.getId();
            Integer posP = idAPos.get(idPerfil);
            if (posP == null) continue;
            for (Map.Entry<Integer, Integer> entrada : p.getAmigos().entrySet()) {
                int idAmigo = entrada.getKey();
                Integer posF = idAPos.get(idAmigo);
                if (posF == null) continue; // ignorar amigos no cargados
                int peso = entrada.getValue() != null ? entrada.getValue() : 1;
                int a = Math.min(posP, posF);
                int b = Math.max(posP, posF);
                String clave = a + "-" + b;
                if (visto.contains(clave)) continue;
                visto.add(clave);
                aristas.add(new GraphVisualizer.Edge(a, b, Math.max(1, peso)));
            }
        }

        System.out.println("Perfiles cargados: " + RedSocial.usuarios.size());

        // Elegir un usuario de ejemplo (el primero disponible)
        Optional<Integer> cualquiera = RedSocial.usuarios.keySet().stream().findFirst();
        if (cualquiera.isEmpty()) {
            System.out.println("No hay perfiles disponibles para mostrar.");
            return;
        }
        int usuarioEjemplo = cualquiera.get();

        Perfil usuario = RedSocial.buscarPerfil(usuarioEjemplo);
        System.out.println("Mostrando sugerencias para usuario: " + usuario.getNombre() + " (id=" + usuario.getId() + ")");

        MotorSugerencias ms = new MotorSugerencias();
        List<Perfil> sugerencias = ms.sugerirAmigos(usuarioEjemplo);
        if (sugerencias.isEmpty()) {
            System.out.println("No hay sugerencias disponibles para este usuario.");
        } else {
            System.out.println("Sugerencias (ordenadas por prioridad):");
            for (Perfil s : sugerencias) {
                System.out.printf(" - %s (id=%d) edad=%d genero=%s\n", s.getNombre(), s.getId(), s.getEdad(), s.getGenero());
            }
        }

        // Mostrar el grafo real de la red (todas las aristas)
        System.out.println("Abriendo ventana con el grafo real de la red (todos los lazos)...");
        GraphVisualizer gv = new GraphVisualizer(m, aristas, etiquetas);
        gv.showWindow();
    }
}
