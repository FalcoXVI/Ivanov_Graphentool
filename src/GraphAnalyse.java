import java.io.*;
import java.util.*;

public class GraphAnalyse {

    private static final int INF = Integer.MAX_VALUE;
    private final int n;
    private final int[][] adj;

    public GraphAnalyse(int[][] adj) { this.adj = adj; this.n = adj.length; }

    /** Liest CSV (Trennzeichen ; , oder Whitespace, optionaler Header). */
    public static GraphAnalyse ausCsvLaden(String pfad) throws IOException {
        List<int[]> rows = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(pfad))) {
            String l; boolean header = false; boolean first = true;
            while ((l = br.readLine()) != null) {
                if (l.trim().isEmpty()) continue;
                String sep = l.contains(";") ? ";" : (l.contains(",") ? "," : "\\s+");
                String[] t = l.split(sep, -1);
                if (first) { first = false; try { Integer.parseInt(t[0].trim()); } catch (Exception e) { header = true; continue; } }
                int off = header ? 1 : 0;
                int[] r = new int[t.length - off];
                for (int i = 0; i < r.length; i++) r[i] = Integer.parseInt(t[i + off].trim());
                rows.add(r);
            }
        }
        return new GraphAnalyse(rows.toArray(new int[0][]));
    }

    /** Distanzmatrix matrizenbasiert: A, A^2, ..., A^(n-1). d(i,j) = kleinstes k mit A^k[i][j] > 0. */
    public int[][] distanzmatrix() {
        int[][] d = new int[n][n];
        for (int i = 0; i < n; i++) for (int j = 0; j < n; j++) d[i][j] = (i == j) ? 0 : (adj[i][j] > 0 ? 1 : INF);
        int[][] pot = adj;
        for (int k = 2; k < n; k++) {
            int[][] neu = new int[n][n];
            for (int i = 0; i < n; i++) for (int j = 0; j < n; j++) for (int m = 0; m < n; m++) neu[i][j] += pot[i][m] * adj[m][j];
            for (int i = 0; i < n; i++) for (int j = 0; j < n; j++) if (i != j && d[i][j] == INF && neu[i][j] > 0) d[i][j] = k;
            pot = neu;
        }
        return d;
    }

    /** Exzentrizitaeten je Knoten (innerhalb der eigenen Komponente). */
    public int[] exzentrizitaeten(int[][] dist) {
        int[] exz = new int[n];
        for (int i = 0; i < n; i++) for (int j = 0; j < n; j++) if (dist[i][j] != INF) exz[i] = Math.max(exz[i], dist[i][j]);
        return exz;
    }

    /** Zusammenhangskomponenten ueber die Erreichbarkeitsmatrix (dist != INF). */
    public List<List<Integer>> komponenten(int[][] dist) {
        List<List<Integer>> komp = new ArrayList<>();
        boolean[] done = new boolean[dist.length];
        for (int i = 0; i < dist.length; i++) {
            if (done[i]) continue;
            List<Integer> c = new ArrayList<>();
            for (int j = 0; j < dist.length; j++) if (dist[i][j] != INF) { c.add(j); done[j] = true; }
            komp.add(c);
        }
        return komp;
    }

    /** Artikulationen: Knoten, deren Entfernen die Komponentenzahl der uebrigen Knoten erhoeht. */
    public List<Integer> artikulationen(List<List<Integer>> komp) {
        List<Integer> art = new ArrayList<>();
        for (int v = 0; v < n; v++) {
            int restOriginal = komp.size();
            for (List<Integer> c : komp) if (c.size() == 1 && c.get(0) == v) { restOriginal--; break; }
            if (kompOhneKnoten(v) > restOriginal) art.add(v);
        }
        return art;
    }

    /** Bruecken: Kanten, deren Entfernen die Komponentenzahl erhoeht. */
    public List<int[]> bruecken(List<List<Integer>> komp) {
        List<int[]> br = new ArrayList<>();
        for (int i = 0; i < n; i++) for (int j = i + 1; j < n; j++) {
            if (adj[i][j] == 0) continue;
            adj[i][j] = adj[j][i] = 0;
            if (komponenten(distanzmatrix()).size() > komp.size()) br.add(new int[]{i, j});
            adj[i][j] = adj[j][i] = 1;
        }
        return br;
    }

    /** Anzahl Komponenten, wenn Knoten v komplett entfernt wird. */
    private int kompOhneKnoten(int v) {
        int m = n - 1;
        if (m == 0) return 0;
        int[][] kl = new int[m][m];
        for (int i = 0, ii = 0; i < n; i++) { if (i == v) continue; for (int j = 0, jj = 0; j < n; j++) { if (j == v) continue; kl[ii][jj++] = adj[i][j]; } ii++; }
        return new GraphAnalyse(kl).komponenten(new GraphAnalyse(kl).distanzmatrix()).size();
    }

    /** Komplette Analyse mit Konsolen-Ausgabe. */
    public void analyseAusgeben() {
        int[][] dist = distanzmatrix();
        int[] exz = exzentrizitaeten(dist);
        int radius = Arrays.stream(exz).min().getAsInt();
        int durchmesser = Arrays.stream(exz).max().getAsInt();
        List<Integer> zentrum = new ArrayList<>();
        for (int i = 0; i < n; i++) if (exz[i] == radius) zentrum.add(i);
        List<List<Integer>> komp = komponenten(dist);

        System.out.println("Knoten: " + n + "\n\nDistanzmatrix:");
        for (int[] z : dist) { for (int x : z) System.out.printf("%4s", x == INF ? "inf" : x); System.out.println(); }
        System.out.println("\nExzentrizitaeten: " + Arrays.toString(exz));
        System.out.println("Radius: " + radius + "  Durchmesser: " + durchmesser + "  Zentrum: " + zentrum);
        System.out.println("Komponenten (" + komp.size() + "): " + komp);
        System.out.println("Artikulationen: " + artikulationen(komp));
        System.out.print("Bruecken: ");
        for (int[] e : bruecken(komp)) System.out.print("(" + e[0] + "," + e[1] + ") ");
        System.out.println();
    }
}