package Service;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class GraphVisualizer {
    public static class Edge {
        public final int a;
        public final int b;
        public final int peso;
        public Edge(int a, int b, int peso) { this.a = a; this.b = b; this.peso = peso; }
    }

    private final int n;
    private final List<Edge> edges;
    private final List<String> labels;

    public GraphVisualizer(int n, List<Edge> edges, List<String> labels) {
        this.n = n;
        this.edges = edges;
        this.labels = labels;
    }

    public void showWindow() {
        if (n <= 0) return;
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
            JFrame f = new JFrame("Network Graph");
            f.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            GraphPanel panel = new GraphPanel(xs, ys, edges, labels);
            panel.setPreferredSize(new Dimension(sizePx, sizePx));
            f.setContentPane(panel);
            f.pack();
            f.setLocationRelativeTo(null);
            f.setVisible(true);
        });
    }

    private static class GraphPanel extends JPanel {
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
        }

        @Override
        protected void paintComponent(Graphics g0) {
            super.paintComponent(g0);
            Graphics2D g = (Graphics2D) g0.create();
            try {
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g.setFont(new Font("SansSerif", Font.PLAIN, 12));

                // draw edges (undirected)
                g.setStroke(new BasicStroke(2f));
                for (Edge e : edges) {
                    int a = e.a, b = e.b;
                    if (a < 0 || a >= xs.length || b < 0 || b >= xs.length) continue;
                    double x1 = xs[a], y1 = ys[a];
                    double x2 = xs[b], y2 = ys[b];

                    g.setColor(Color.DARK_GRAY);
                    g.drawLine((int) x1, (int) y1, (int) x2, (int) y2);

                    // draw peso near middle of the edge
                    String pesoText = Integer.toString(e.peso);
                    double mx = (x1 + x2) / 2;
                    double my = (y1 + y2) / 2;
                    g.setColor(new Color(0, 120, 0));
                    g.drawString(pesoText, (int) (mx + 4), (int) (my - 4));
                }

                // draw nodes on top
                int nodeRadius = 18;
                for (int i = 0; i < xs.length; i++) {
                    int x = (int) xs[i];
                    int y = (int) ys[i];

                    // fill circle
                    g.setColor(new Color(70, 130, 180));
                    g.fillOval(x - nodeRadius, y - nodeRadius, nodeRadius * 2, nodeRadius * 2);

                    // border
                    g.setColor(Color.BLACK);
                    g.setStroke(new BasicStroke(1.5f));
                    g.drawOval(x - nodeRadius, y - nodeRadius, nodeRadius * 2, nodeRadius * 2);

                    // node label (from labels if provided)
                    String label = (labels != null && i < labels.size()) ? labels.get(i) : Integer.toString(i);
                    FontMetrics fm = g.getFontMetrics();
                    int lw = fm.stringWidth(label);
                    int lh = fm.getAscent();
                    g.setColor(Color.WHITE);
                    g.drawString(label, x - lw / 2, y + lh / 2 - 2);
                }
            } finally {
                g.dispose();
            }
        }
    }
}
