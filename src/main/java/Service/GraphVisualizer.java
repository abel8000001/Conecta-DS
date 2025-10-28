package Service;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class GraphVisualizer {

    private static final Logger log = LogManager.getLogger(GraphVisualizer.class);

    // Clase interna para representar las aristas
    public static class Edge {
        public final int a;
        public final int b;
        public final int peso;

        public Edge(int a, int b, int peso) {
            this.a = a;
            this.b = b;
            this.peso = peso;
        }
    }

    private final int n;
    private final List<Edge> edges;
    private final List<String> labels;

    // Constructor con validación
    public GraphVisualizer(int n, List<Edge> edges, List<String> labels) {
        try {
            log.info("Inicializando GraphVisualizer con " + n + " nodos y " + (edges != null ? edges.size() : 0) + " aristas.");
            if (n <= 0) {
                throw new IllegalArgumentException("El número de nodos debe ser mayor a 0.");
            }
            if (edges == null) {
                throw new IllegalArgumentException("La lista de aristas no puede ser nula.");
            }

            this.n = n;
            this.edges = edges;
            this.labels = labels;
            log.info("GraphVisualizer creado correctamente.");
        } catch (Exception e) {
            log.error("Error al crear el visualizador: " + e.getMessage(), e);
            throw new RuntimeException("Error al crear el visualizador: " + e.getMessage());
        }
    }

    // Función para mostrar la ventana con el grafo
    public void showWindow() {
        try {
            log.info("Mostrando ventana del grafo...");
            if (n <= 0) {
                log.error("Número de nodos inválido, no se puede mostrar el grafo.");
                return;
            }
            if (edges == null || edges.isEmpty()) {
                log.info("No hay conexiones para mostrar en el grafo.");
                System.out.println("No hay conexiones para mostrar.");
                return;
            }

            final int sizePx = Math.max(600, Math.min(1400, n * 40));
            final double centerX = sizePx / 2.0;
            final double centerY = sizePx / 2.0;
            final double radius = Math.max(80, sizePx / 2.0 - 100);

            final double[] xs = new double[n];
            final double[] ys = new double[n];

            for (int i = 0; i < n; i++) {
                double angle = 2 * Math.PI * i / n;
                xs[i] = centerX + Math.cos(angle) * radius;
                ys[i] = centerY + Math.sin(angle) * radius;
            }

            SwingUtilities.invokeLater(() -> {
                try {
                    log.info("Creando ventana Swing para mostrar el grafo.");
                    JFrame f = new JFrame("Network Graph");
                    f.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
                    GraphPanel panel = new GraphPanel(xs, ys, edges, labels);
                    panel.setPreferredSize(new Dimension(sizePx, sizePx));
                    f.setContentPane(panel);
                    f.pack();
                    f.setLocationRelativeTo(null);
                    f.setVisible(true);
                    log.info("Ventana del grafo mostrada exitosamente.");
                } catch (Exception e) {
                    log.error("Error al crear la ventana del grafo: " + e.getMessage(), e);
                    System.out.println("Error al crear la ventana: " + e.getMessage());
                }
            });
        } catch (Exception e) {
            log.error("Error al mostrar el grafo: " + e.getMessage(), e);
            System.out.println("Error al mostrar el grafo: " + e.getMessage());
        }
    }

    // Panel interno para dibujar el grafo
    private static class GraphPanel extends JPanel {
        private static final Logger log = LogManager.getLogger(GraphPanel.class);
        private final double[] xs;
        private final double[] ys;
        private final List<Edge> edges;
        private final List<String> labels;

        GraphPanel(double[] xs, double[] ys, List<Edge> edges, List<String> labels) {
            this.xs = xs;
            this.ys = ys;
            this.edges = edges;
            this.labels = labels;
            setBackground(Color.WHITE);
            log.info("GraphPanel inicializado correctamente con " + edges.size() + " aristas.");
        }

        @Override
        protected void paintComponent(Graphics g0) {
            super.paintComponent(g0);
            Graphics2D g = (Graphics2D) g0.create();

            try {
                if (xs == null || ys == null || edges == null) {
                    log.error("Datos insuficientes para dibujar el grafo.");
                    System.out.println("Datos insuficientes para dibujar el grafo.");
                    return;
                }

                log.info("Iniciando dibujo del grafo con " + xs.length + " nodos.");
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g.setFont(new Font("SansSerif", Font.PLAIN, 12));

                // Dibujar aristas
                g.setStroke(new BasicStroke(2f));
                for (Edge e : edges) {
                    if (e == null) continue;
                    int a = e.a, b = e.b;
                    if (a < 0 || a >= xs.length || b < 0 || b >= xs.length) continue;

                    double x1 = xs[a], y1 = ys[a];
                    double x2 = xs[b], y2 = ys[b];

                    g.setColor(Color.DARK_GRAY);
                    g.drawLine((int) x1, (int) y1, (int) x2, (int) y2);

                    String pesoText = Integer.toString(e.peso);
                    double mx = (x1 + x2) / 2;
                    double my = (y1 + y2) / 2;
                    g.setColor(new Color(0, 120, 0));
                    g.drawString(pesoText, (int) (mx + 4), (int) (my - 4));
                }

                // Dibujar nodos
                int nodeRadius = 18;
                for (int i = 0; i < xs.length; i++) {
                    int x = (int) xs[i];
                    int y = (int) ys[i];

                    g.setColor(new Color(70, 130, 180));
                    g.fillOval(x - nodeRadius, y - nodeRadius, nodeRadius * 2, nodeRadius * 2);

                    g.setColor(Color.BLACK);
                    g.setStroke(new BasicStroke(1.5f));
                    g.drawOval(x - nodeRadius, y - nodeRadius, nodeRadius * 2, nodeRadius * 2);

                    String label = (labels != null && i < labels.size()) ? labels.get(i) : Integer.toString(i);
                    FontMetrics fm = g.getFontMetrics();
                    int lw = fm.stringWidth(label);
                    int lh = fm.getAscent();

                    g.setColor(Color.WHITE);
                    g.drawString(label, x - lw / 2, y + lh / 2 - 2);
                }

                log.info("Grafo dibujado exitosamente.");

            } catch (Exception e) {
                log.error("Error al dibujar el grafo: " + e.getMessage(), e);
                System.out.println("Error al dibujar el grafo: " + e.getMessage());
            } finally {
                g.dispose();
            }
        }
    }
}
