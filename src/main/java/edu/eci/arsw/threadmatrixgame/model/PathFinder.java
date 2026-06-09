package edu.eci.arsw.threadmatrixgame.model;

import java.util.*;

/**
 * Utilidad de búsqueda de caminos mediante BFS (Breadth-First Search).
 * Soporta movimiento en las 8 direcciones cardinales e intercardinalales.
 */
public class PathFinder {

    /** Las 8 direcciones posibles: N, S, O, E, NO, NE, SO, SE. */
    private static final int[][] DIRS = {
        { 0,-1},{ 0, 1},{-1, 0},{ 1, 0},
        {-1,-1},{ 1,-1},{-1, 1},{ 1, 1}
    };

    /**
     * Calcula el primer paso del camino más corto entre dos celdas del tablero.
     *
     * @param fromCol columna de origen
     * @param fromRow fila de origen
     * @param toCol   columna de destino
     * @param toRow   fila de destino
     * @param blocked conjunto de claves {@code "col,row"} de celdas infranqueables
     * @param cols    número total de columnas del tablero
     * @param rows    número total de filas del tablero
     * @return array {@code [col, row]} del primer paso a dar, o {@code null}
     *         si ya se está en el destino o no existe camino
     */
    public static int[] nextStep(int fromCol, int fromRow,
                                  int toCol,   int toRow,
                                  Set<String>  blocked,
                                  int cols,    int rows) {
        if (fromCol == toCol && fromRow == toRow) return null;

        String start = key(fromCol, fromRow);
        Map<String, String> parent = new HashMap<>();
        Queue<int[]> queue = new LinkedList<>();

        parent.put(start, null);
        queue.add(new int[]{fromCol, fromRow});

        while (!queue.isEmpty()) {
            int[] cur = queue.poll();
            for (int[] d : DIRS) {
                int nc = cur[0] + d[0];
                int nr = cur[1] + d[1];
                if (nc < 0 || nc >= cols || nr < 0 || nr >= rows) continue;
                String k = key(nc, nr);
                if (blocked.contains(k) || parent.containsKey(k)) continue;
                parent.put(k, key(cur[0], cur[1]));
                if (nc == toCol && nr == toRow) {
                    String step = k;
                    while (!start.equals(parent.get(step))) {
                        step = parent.get(step);
                    }
                    String[] p = step.split(",");
                    return new int[]{Integer.parseInt(p[0]), Integer.parseInt(p[1])};
                }
                queue.add(new int[]{nc, nr});
            }
        }
        return null;
    }

    /**
     * Genera la clave de cadena para una celda del tablero.
     *
     * @param col columna
     * @param row fila
     * @return cadena con formato {@code "col,row"}
     */
    public static String key(int col, int row) {
        return col + "," + row;
    }
}
