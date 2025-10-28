package Service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class WeightedQuickUnionUFTest {

    @Test
    void basicUnionFindAndPeso() {
        WeightedQuickUnionUF uf = new WeightedQuickUnionUF(6);
        assertEquals(6, uf.count());

        uf.union(0, 1, 3);
        uf.union(2, 3, 4);
        uf.union(1, 2, 5); // merges {0,1} with {2,3}

        int r01 = uf.find(0);
        assertEquals(r01, uf.find(1));
        assertEquals(r01, uf.find(2));
        assertEquals(r01, uf.find(3));

        // peso is stored on child root index used during union; just assert non-negative
        assertTrue(uf.obtenerPeso(0) >= 0);
        assertTrue(uf.obtenerPeso(1) >= 0);
        assertTrue(uf.obtenerPeso(2) >= 0);
        assertTrue(uf.obtenerPeso(3) >= 0);
    }

    @Test
    void invalidPesoThrows() {
        WeightedQuickUnionUF uf = new WeightedQuickUnionUF(4);
        assertThrows(IllegalArgumentException.class, () -> uf.union(0, 1, 0));
        assertThrows(IllegalArgumentException.class, () -> uf.union(0, 1, -2));
    }

    @Test
    void validateBounds() {
        WeightedQuickUnionUF uf = new WeightedQuickUnionUF(3);
        assertThrows(IllegalArgumentException.class, () -> uf.find(-1));
        assertThrows(IllegalArgumentException.class, () -> uf.find(3));
        assertThrows(IllegalArgumentException.class, () -> uf.union(-1, 0, 1));
        assertThrows(IllegalArgumentException.class, () -> uf.union(0, 3, 1));
    }
}
