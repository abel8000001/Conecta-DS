package Service;

public class WeightedQuickUnionUF {
    private int[] parent;   // parent[i] = parent of i
    private int[] size;     // size[i] = number of elements in subtree rooted at i
    private int[] peso;
    private int count;      // number of components

    public WeightedQuickUnionUF(int n) {
        count = n;
        parent = new int[n];
        size = new int[n];
        peso = new int[n];
        for (int i = 0; i < n; i++) {
            parent[i] = i;
            size[i] = 1;
            peso[i] = 0;
        }
    }

    public int count() {
        return count;
    }

    public int find(int p) {
        validate(p);
        while (p != parent[p])
            p = parent[p];
        return p;
    }

    @Deprecated
    public boolean connected(int p, int q) {
        return find(p) == find(q);
    }

    private void validate(int p) {
        int n = parent.length;
        if (p < 0 || p >= n) {
            throw new IllegalArgumentException("index " + p + " is not between 0 and " + (n-1));
        }
    }

    /**
     * Merge the set containing {@code p} with the set containing {@code q},
     * attaching the smaller tree's root under the larger tree's root,
     * and store the provided {@code pesoAmistad} on the child root link.
     *
     * @param p one element
     * @param q the other element
     */
    public void union(int p, int q, int pesoAmistad) {
        validate(p);
        validate(q);
        if (pesoAmistad < 1) {
            throw new IllegalArgumentException("peso debe ser >= 1");
        }

        int rootP = find(p);
        int rootQ = find(q);
        if (rootP == rootQ) return;

        // Attach smaller tree under larger tree (by size)
        if (size[rootP] < size[rootQ]) {
            parent[rootP] = rootQ;        // attach rootP under rootQ
            peso[rootP] = pesoAmistad;    // store peso on the child root
            size[rootQ] += size[rootP];
        } else {
            parent[rootQ] = rootP;        // attach rootQ under rootP
            peso[rootQ] = pesoAmistad;    // store peso on the child root
            size[rootP] += size[rootQ];
        }
        count--;
    }

    public int obtenerPeso(int i) {
        validate(i);
        return peso[i];
    }
}