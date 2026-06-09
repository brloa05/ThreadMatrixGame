package edu.eci.arsw.threadmatrixgame.model;

import edu.eci.arsw.threadmatrixgame.view.GameBoard;

import java.awt.Color;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Actor principal de la simulación. Corre en su propio hilo y aplica
 * una estrategia de navegación en cuatro niveles para alcanzar el
 * {@link Telefono} más cercano evitando a los {@link Agente}.
 *
 * <p>Estrategia de movimiento (por orden de preferencia):</p>
 * <ol>
 *   <li>BFS evitando paredes y zona de peligro (radio {@value #DANGER_RADIUS} alrededor de agentes)</li>
 *   <li>BFS evitando paredes y posiciones exactas de agentes</li>
 *   <li>BFS evitando solo paredes (Neo acorralado, intenta llegar de todas formas)</li>
 *   <li>Fuga: se mueve a la celda que maximiza la distancia al agente más cercano</li>
 * </ol>
 *
 * <p><b>Condición de victoria:</b> Neo ocupa la misma celda que un {@link Telefono}.</p>
 */
public class Neo extends Actor {

    /** Radio en celdas alrededor de cada agente considerado zona de peligro. */
    private static final int DANGER_RADIUS = 2;

    /** Crea a Neo con color negro. */
    public Neo() {
        super("NEO", Color.BLACK);
    }

    /**
     * Bucle principal del hilo. Cada 300 ms calcula el mejor paso hacia
     * el teléfono más cercano y verifica la condición de victoria.
     */
    @Override
    public void run() {
        while (isRunning()) {
            try {
                Thread.sleep(300);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
            if (!isRunning()) break;

            List<Figure> figures = getBoard().getFigures();

            Telefono target = nearestTelefono(figures);
            if (target == null) break;

            Set<String> walls      = new HashSet<>();
            Set<String> agentCells = new HashSet<>();
            Set<String> dangerZone = new HashSet<>();

            for (Figure f : figures) {
                if (f instanceof Muro) {
                    walls.add(PathFinder.key(f.getCol(), f.getRow()));
                }
                if (f instanceof Agente) {
                    agentCells.add(PathFinder.key(f.getCol(), f.getRow()));
                    for (int dc = -DANGER_RADIUS; dc <= DANGER_RADIUS; dc++) {
                        for (int dr = -DANGER_RADIUS; dr <= DANGER_RADIUS; dr++) {
                            int nc = f.getCol() + dc;
                            int nr = f.getRow() + dr;
                            if (nc >= 0 && nc < GameBoard.COLS
                                    && nr >= 0 && nr < GameBoard.ROWS) {
                                dangerZone.add(PathFinder.key(nc, nr));
                            }
                        }
                    }
                }
            }

            int[] step = null;

            // Nivel 1: ruta segura alejada de la zona de peligro
            Set<String> blocked1 = new HashSet<>(walls);
            blocked1.addAll(dangerZone);
            step = PathFinder.nextStep(getCol(), getRow(),
                    target.getCol(), target.getRow(),
                    blocked1, GameBoard.COLS, GameBoard.ROWS);

            // Nivel 2: ruta cautelosa evitando posiciones exactas de agentes
            if (step == null) {
                Set<String> blocked2 = new HashSet<>(walls);
                blocked2.addAll(agentCells);
                step = PathFinder.nextStep(getCol(), getRow(),
                        target.getCol(), target.getRow(),
                        blocked2, GameBoard.COLS, GameBoard.ROWS);
            }

            // Nivel 3: ruta directa evitando solo paredes
            if (step == null) {
                step = PathFinder.nextStep(getCol(), getRow(),
                        target.getCol(), target.getRow(),
                        walls, GameBoard.COLS, GameBoard.ROWS);
            }

            // Nivel 4: sin camino al teléfono, huir del agente más cercano
            if (step == null) {
                step = fleeStep(figures, walls);
            }

            if (step != null) moveTo(step[0], step[1]);

            // Verificar condición de victoria
            for (Figure f : getBoard().getFigures()) {
                if (f instanceof Telefono
                        && f.getCol() == getCol()
                        && f.getRow() == getRow()) {
                    getBoard().endGame("NEO GANA — Teléfono obtenido.");
                    return;
                }
            }
        }
    }

    /**
     * Calcula el paso de fuga: de las 8 celdas adyacentes libres de paredes,
     * elige la que maximiza la distancia al agente más cercano.
     *
     * @param figures lista de todas las figuras
     * @param walls   conjunto de celdas bloqueadas por muros
     * @return coordenadas {@code [col, row]} del mejor paso, o {@code null} si está encerrado
     */
    private int[] fleeStep(List<Figure> figures, Set<String> walls) {
        int[][] dirs = {
            { 0,-1},{ 0, 1},{-1, 0},{ 1, 0},
            {-1,-1},{ 1,-1},{-1, 1},{ 1, 1}
        };

        int[] best = null;
        double bestScore = Double.NEGATIVE_INFINITY;

        for (int[] d : dirs) {
            int nc = getCol() + d[0];
            int nr = getRow() + d[1];
            if (nc < 0 || nc >= GameBoard.COLS || nr < 0 || nr >= GameBoard.ROWS) continue;
            if (walls.contains(PathFinder.key(nc, nr))) continue;

            double minAgentDist = Double.MAX_VALUE;
            for (Figure f : figures) {
                if (f instanceof Agente) {
                    double dist = Math.hypot(f.getCol() - nc, f.getRow() - nr);
                    if (dist < minAgentDist) minAgentDist = dist;
                }
            }

            if (minAgentDist > bestScore) {
                bestScore = minAgentDist;
                best = new int[]{nc, nr};
            }
        }

        return best;
    }

    /**
     * Encuentra el {@link Telefono} más cercano a Neo por distancia euclidiana.
     *
     * @param figures lista de todas las figuras
     * @return el teléfono más cercano, o {@code null} si no hay ninguno
     */
    private Telefono nearestTelefono(List<Figure> figures) {
        Telefono nearest = null;
        double minDist = Double.MAX_VALUE;
        for (Figure f : figures) {
            if (f instanceof Telefono) {
                double d = Math.hypot(f.getCol() - getCol(), f.getRow() - getRow());
                if (d < minDist) {
                    minDist = d;
                    nearest = (Telefono) f;
                }
            }
        }
        return nearest;
    }
}
