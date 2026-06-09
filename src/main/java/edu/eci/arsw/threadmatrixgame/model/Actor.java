package edu.eci.arsw.threadmatrixgame.model;

import edu.eci.arsw.threadmatrixgame.view.GameBoard;
import java.awt.Color;
import java.util.Random;

/**
 * Figura móvil que corre en su propio hilo de ejecución.
 * Implementa {@link Runnable} porque ya extiende {@link Figure} y Java
 * no permite herencia múltiple; cada instancia se envuelve en un {@link Thread}.
 *
 * <p>El movimiento es atómico: la verificación de colisión y la actualización
 * de posición ocurren dentro de un bloque {@code synchronized(board)} para
 * evitar que dos actores acaben en la misma celda simultáneamente.</p>
 */
public abstract class Actor extends Figure implements Runnable {

    private GameBoard board;

    /** Flag de control del hilo; {@code volatile} garantiza visibilidad entre hilos. */
    private volatile boolean running = true;

    /**
     * @param name  nombre del actor
     * @param color color de relleno
     */
    public Actor(String name, Color color) {
        super(name, -1, -1, color, null);
    }

    /**
     * Asigna el tablero sobre el que opera el actor.
     * Necesario para validar límites, colisiones y solicitar repintado.
     *
     * @param board tablero de juego
     */
    public void setBoard(GameBoard board) {
        this.board = board;
    }

    /** @return referencia al tablero, accesible desde subclases */
    protected GameBoard getBoard() { return board; }

    // ── Movimientos en 8 direcciones ─────────────────────────────────────────

    /** Mueve el actor una celda hacia arriba. */
    public void moveUp()        { moveTo(getCol(),     getRow() - 1); }

    /** Mueve el actor una celda hacia abajo. */
    public void moveDown()      { moveTo(getCol(),     getRow() + 1); }

    /** Mueve el actor una celda hacia la izquierda. */
    public void moveLeft()      { moveTo(getCol() - 1, getRow());     }

    /** Mueve el actor una celda hacia la derecha. */
    public void moveRight()     { moveTo(getCol() + 1, getRow());     }

    /** Mueve el actor una celda en diagonal arriba-izquierda. */
    public void moveUpLeft()    { moveTo(getCol() - 1, getRow() - 1); }

    /** Mueve el actor una celda en diagonal arriba-derecha. */
    public void moveUpRight()   { moveTo(getCol() + 1, getRow() - 1); }

    /** Mueve el actor una celda en diagonal abajo-izquierda. */
    public void moveDownLeft()  { moveTo(getCol() - 1, getRow() + 1); }

    /** Mueve el actor una celda en diagonal abajo-derecha. */
    public void moveDownRight() { moveTo(getCol() + 1, getRow() + 1); }

    /**
     * Intenta mover el actor a la celda indicada.
     * La operación es atómica: verifica límites, colisión y actualiza posición
     * dentro de un bloque {@code synchronized(board)}.
     *
     * @param newCol columna destino
     * @param newRow fila destino
     */
    protected void moveTo(int newCol, int newRow) {
        if (board == null) return;
        synchronized (board) {
            if (!board.isGameRunning()) return;
            if (!isInBounds(newCol, newRow)) return;
            if (board.isOccupied(newCol, newRow, this)) return;
            setCol(newCol);
            setRow(newRow);
        }
        board.repaint();
    }

    /**
     * @param col columna a verificar
     * @param row fila a verificar
     * @return {@code true} si la celda está dentro del tablero
     */
    private boolean isInBounds(int col, int row) {
        return col >= 0 && col < GameBoard.COLS && row >= 0 && row < GameBoard.ROWS;
    }

    /** Detiene el hilo en el próximo ciclo del bucle {@code run()}. */
    public void stopThread()  { running = false; }

    /** Reactiva el flag para permitir iniciar un nuevo ciclo de ejecución. */
    public void resetThread() { running = true;  }

    /**
     * @return {@code true} si el hilo debe continuar ejecutándose;
     *         {@code false} si fue detenido manualmente o el juego terminó
     */
    protected boolean isRunning() {
        return running && (board == null || board.isGameRunning());
    }

    /**
     * Elige una de las 8 direcciones al azar y ejecuta el movimiento.
     *
     * @param random instancia de {@link Random} del hilo llamador
     */
    protected void randomMove(Random random) {
        switch (random.nextInt(8)) {
            case 0 -> moveUp();
            case 1 -> moveDown();
            case 2 -> moveLeft();
            case 3 -> moveRight();
            case 4 -> moveUpLeft();
            case 5 -> moveUpRight();
            case 6 -> moveDownLeft();
            case 7 -> moveDownRight();
        }
    }
}
