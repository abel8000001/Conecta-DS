package Service;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class GraphVisualizerTest {

    @Test
    void constructorValidatesArguments() {
        List<GraphVisualizer.Edge> edges = new ArrayList<>();
        edges.add(new GraphVisualizer.Edge(0, 1, 2));
        List<String> labels = List.of("0", "1");

        GraphVisualizer gv = new GraphVisualizer(2, edges, labels);
        assertNotNull(gv);

        assertThrows(RuntimeException.class, () -> new GraphVisualizer(0, edges, labels));
        assertThrows(RuntimeException.class, () -> new GraphVisualizer(2, null, labels));
    }
}
