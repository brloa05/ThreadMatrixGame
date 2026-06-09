package edu.eci.arsw.threadmatrixgame.model;

import edu.eci.arsw.threadmatrixgame.view.GameBoard;

import java.awt.Color;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Actor antagonista que persigue a {@link Neo} por la ruta más corta.
 * Corre en su propio hilo y utiliza BFS para calcular el camino óptimo.
 *
 * <p>Obstáculos para el Agente: {@link Muro}, {@link Telefono} y otros {@link Agente}.
 * Los teléfonos actúan como muros: los agentes no pueden atravesarlos.</p>
 *
 * <p><b>Condición de derrota:</b> el Agente ocupa la misma celda que Neo.</p>
 */
public class Agente extends Actor {

    /** Crea un agente con color morado. */
    public Agente() {
        super("Agente", new Color(128, 0, 128));
    }

    /**
     * Bucle principal del hilo. Cada 300 ms calcula el siguiente paso
     * hacia Neo mediante BFS y verifica si lo ha capturado.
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

            // Localizar a Neo
            int neoCol = -1, neoRow = -1;
            for (Figure f : figures) {
                if (f instanceof Neo) {
                    neoCol = f.getCol();
                    neoRow = f.getRow();
                    break;
                }
            }
            if (neoCol == -1) break;

            // Construir conjunto de obstáculos: Muros, Teléfonos y otros Agentes
            Set<String> blocked = new HashSet<>();
            for (Figure f : figures) {
                if (f instanceof Muro || f instanceof Telefono) {
                    blocked.add(PathFinder.key(f.getCol(), f.getRow()));
                }
                if (f instanceof Agente && f != this) {
                    blocked.add(PathFinder.key(f.getCol(), f.getRow()));
                }
            }

            int[] step = PathFinder.nextStep(getCol(), getRow(),
                                              neoCol, neoRow,
                                              blocked, GameBoard.COLS, GameBoard.ROWS);
            if (step != null) {
                moveTo(step[0], step[1]);
            }

            // Verificar captura usando la posición actual de Neo
            for (Figure f : getBoard().getFigures()) {
                if (f instanceof Neo && f.getCol() == getCol() && f.getRow() == getRow()) {
                    getBoard().endGame("SIMULACIÓN TERMINADA — Neo fue capturado.");
                    return;
                }
            }
        }
    }
}
