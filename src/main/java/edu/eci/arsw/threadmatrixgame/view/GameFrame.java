package edu.eci.arsw.threadmatrixgame.view;

import edu.eci.arsw.threadmatrixgame.model.Actor;
import edu.eci.arsw.threadmatrixgame.model.Figure;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Ventana principal de la aplicación.
 * Contiene el {@link GameBoard}, los botones de control y gestiona
 * el ciclo de vida de los hilos de los actores.
 *
 * <p>El botón <b>Iniciar</b> coloca las figuras aleatoriamente (solo la primera vez
 * o tras el fin de una partida) y arranca un {@link Thread} daemon por cada {@link Actor}.
 * El botón <b>Detener</b> para todos los hilos sin reiniciar las posiciones,
 * permitiendo reanudar desde el estado actual.</p>
 */
public class GameFrame extends JFrame {

    private final GameBoard board;
    private final List<Figure> figures = new ArrayList<>();
    private final List<Thread> threads = new ArrayList<>();

    /** {@code true} si las figuras ya fueron colocadas en el tablero al menos una vez. */
    private boolean placed = false;

    private final JButton btnStart;
    private final JButton btnStop;

    /** Construye la ventana, configura el layout y registra los listeners. */
    public GameFrame() {
        setTitle("Thread Matrix Game");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        board = new GameBoard(figures);

        btnStart = new JButton("Iniciar");
        btnStop  = new JButton("Detener");
        btnStop.setEnabled(false);

        styleButton(btnStart, new Color(0, 180, 0));
        styleButton(btnStop,  new Color(200, 50, 50));

        btnStart.addActionListener(e -> startSimulation());
        btnStop.addActionListener(e  -> stopSimulation());

        JPanel btnPanel = new JPanel(new GridLayout(1, 2, 8, 0));
        btnPanel.setBackground(Color.BLACK);
        btnPanel.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
        btnPanel.add(btnStart);
        btnPanel.add(btnStop);

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(Color.BLACK);
        wrapper.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        wrapper.add(btnPanel, BorderLayout.NORTH);
        wrapper.add(board,    BorderLayout.CENTER);

        add(wrapper);
        pack();
        setLocationRelativeTo(null);

        board.setOnGameEnd(() -> {
            btnStart.setEnabled(true);
            btnStop.setEnabled(false);
            threads.clear();
            placed = false;
        });
    }

    // ── Control de simulación ─────────────────────────────────────────────────

    /**
     * Inicia o reanuda la simulación.
     * Si es la primera ejecución (o tras fin de partida), coloca las figuras
     * aleatoriamente. Luego crea y arranca un hilo daemon por cada {@link Actor}.
     */
    public void startSimulation() {
        board.resetGame();
        if (!placed) {
            board.placeAllRandomly();
            placed = true;
        }
        threads.clear();

        for (Figure f : figures) {
            if (f instanceof Actor a) {
                a.resetThread();
                Thread t = new Thread(a);
                t.setDaemon(true);
                threads.add(t);
            }
        }
        for (Thread t : threads) t.start();

        btnStart.setEnabled(false);
        btnStop.setEnabled(true);
    }

    /**
     * Detiene todos los hilos de actores sin modificar sus posiciones.
     * Permite reanudar la simulación desde el estado actual.
     */
    public void stopSimulation() {
        for (Figure f : figures) {
            if (f instanceof Actor a) a.stopThread();
        }
        for (Thread t : threads) t.interrupt();
        threads.clear();

        btnStart.setEnabled(true);
        btnStop.setEnabled(false);
        board.repaint();
    }

    // ── Accesores ─────────────────────────────────────────────────────────────

    /** @return el panel del tablero de juego */
    public GameBoard getBoard()      { return board; }

    /** @return lista mutable de figuras del juego */
    public List<Figure> getFigures() { return figures; }

    // ── Helpers ───────────────────────────────────────────────────────────────

    /**
     * Aplica el estilo visual oscuro al botón dado.
     *
     * @param btn botón a estilizar
     * @param fg  color del texto y borde
     */
    private void styleButton(JButton btn, Color fg) {
        btn.setForeground(fg);
        btn.setBackground(new Color(30, 30, 30));
        btn.setOpaque(true);
        btn.setFocusPainted(false);
        btn.setFont(new Font("Monospaced", Font.BOLD, 13));
        btn.setBorder(BorderFactory.createLineBorder(fg, 1));
    }
}
