package edu.eci.arsw.threadmatrixgame.view;

import edu.eci.arsw.threadmatrixgame.model.*;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Panel Swing que representa el tablero de juego.
 * Gestiona la lista de figuras, el estado de la simulación y el pintado.
 *
 * <p>El flag {@code gameRunning} es un {@link AtomicBoolean} para garantizar
 * que {@link #endGame(String)} solo se ejecute una vez aunque varios hilos
 * lo invoquen simultáneamente.</p>
 */
public class GameBoard extends JPanel {

    /** Número de columnas del tablero. */
    public static final int COLS      = 40;

    /** Número de filas del tablero. */
    public static final int ROWS      = 20;

    /** Tamaño en píxeles de cada celda. */
    public static final int CELL_SIZE = 30;

    private static final Color GRID_COLOR       = new Color(0, 100, 0);
    private static final Color BACKGROUND_COLOR = new Color(10, 10, 10);

    private final List<Figure> figures;

    /**
     * Controla si la simulación está activa.
     * Uso de {@link AtomicBoolean} para operaciones compare-and-set atómicas
     * y prevenir múltiples llamadas concurrentes a {@link #endGame(String)}.
     */
    private final AtomicBoolean gameRunning = new AtomicBoolean(true);

    /** Callback invocado en el EDT cuando la simulación termina. */
    private Runnable onGameEnd;

    /**
     * @param figures lista compartida de figuras; el tablero la referencia directamente
     */
    public GameBoard(List<Figure> figures) {
        this.figures = figures;
        setPreferredSize(new Dimension(COLS * CELL_SIZE, ROWS * CELL_SIZE));
        setBackground(BACKGROUND_COLOR);
    }

    // ── Estado ────────────────────────────────────────────────────────────────

    /** @return {@code true} si la simulación está en curso */
    public boolean isGameRunning() { return gameRunning.get(); }

    /**
     * Registra el callback que se ejecuta al terminar el juego.
     *
     * @param callback acción a ejecutar en el EDT tras cerrar el diálogo
     */
    public void setOnGameEnd(Runnable callback) { this.onGameEnd = callback; }

    /** Reactiva el flag de simulación para permitir una nueva partida. */
    public void resetGame() { gameRunning.set(true); }

    /**
     * Devuelve una copia de la lista de figuras para iteración segura desde hilos.
     *
     * @return nueva lista con las mismas referencias de figura
     */
    public List<Figure> getFigures() {
        return new ArrayList<>(figures);
    }

    /**
     * Termina la simulación de forma segura entre hilos.
     * Utiliza {@code compareAndSet} para garantizar que solo el primer hilo
     * en llamar este método muestre el diálogo; las llamadas posteriores se ignoran.
     *
     * @param message mensaje a mostrar en el diálogo de fin de partida
     */
    public void endGame(String message) {
        if (!gameRunning.compareAndSet(true, false)) return;
        repaint();
        SwingUtilities.invokeLater(() -> {
            JOptionPane.showMessageDialog(this, message, "Simulación terminada",
                                          JOptionPane.INFORMATION_MESSAGE);
            if (onGameEnd != null) onGameEnd.run();
        });
    }

    // ── Colocación aleatoria ──────────────────────────────────────────────────

    /**
     * Asigna posiciones aleatorias a todas las figuras garantizando que
     * ninguna quede superpuesta con otra.
     */
    public void placeAllRandomly() {
        Set<String> occupied = new HashSet<>();
        Random random = new Random();
        for (Figure f : figures) {
            int col, row;
            do {
                col = random.nextInt(COLS);
                row = random.nextInt(ROWS);
            } while (occupied.contains(col + "," + row));
            f.setCol(col);
            f.setRow(row);
            occupied.add(col + "," + row);
        }
    }

    // ── Detección de colisiones ───────────────────────────────────────────────

    /**
     * Determina si una celda está ocupada para el actor {@code mover}.
     *
     * <p>Reglas especiales:</p>
     * <ul>
     *   <li>{@link Neo} puede entrar en celdas de {@link Telefono} (condición de victoria).</li>
     *   <li>{@link Agente} puede entrar en la celda de {@link Neo} (condición de captura).</li>
     * </ul>
     *
     * @param col   columna a verificar
     * @param row   fila a verificar
     * @param mover figura que intenta moverse
     * @return {@code true} si la celda está bloqueada para {@code mover}
     */
    public boolean isOccupied(int col, int row, Figure mover) {
        for (Figure f : figures) {
            if (f == mover) continue;
            if (f.getCol() == col && f.getRow() == row) {
                if (mover instanceof Neo    && f instanceof Telefono) continue;
                if (mover instanceof Agente && f instanceof Neo)      continue;
                return true;
            }
        }
        return false;
    }

    // ── Pintado ───────────────────────────────────────────────────────────────

    /**
     * Método de pintado de Swing. Dibuja la cuadrícula y luego todas las figuras.
     *
     * @param g contexto gráfico proporcionado por Swing
     */
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        drawGrid(g2);
        drawFigures(g2);
    }

    /**
     * Dibuja las líneas de la cuadrícula.
     *
     * @param g contexto gráfico 2D
     */
    private void drawGrid(Graphics2D g) {
        g.setColor(GRID_COLOR);
        g.setStroke(new BasicStroke(1));
        for (int c = 0; c <= COLS; c++) {
            g.drawLine(c * CELL_SIZE, 0, c * CELL_SIZE, ROWS * CELL_SIZE);
        }
        for (int r = 0; r <= ROWS; r++) {
            g.drawLine(0, r * CELL_SIZE, COLS * CELL_SIZE, r * CELL_SIZE);
        }
    }

    /**
     * Delega el dibujo de cada figura a su propio método {@link Figure#draw}.
     *
     * @param g contexto gráfico 2D
     */
    private void drawFigures(Graphics2D g) {
        for (Figure f : figures) {
            f.draw(g, CELL_SIZE);
        }
    }
}
