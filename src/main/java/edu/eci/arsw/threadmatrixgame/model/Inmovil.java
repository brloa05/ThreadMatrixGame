package edu.eci.arsw.threadmatrixgame.model;

import java.awt.Color;

/**
 * Figura estática del tablero.
 * No posee lógica de movimiento ni ejecuta en un hilo propio.
 * Sus subclases ({@link Telefono}, {@link Muro}) definen color y símbolo.
 */
public abstract class Inmovil extends Figure {

    /**
     * @param name   nombre de la figura
     * @param color  color de relleno
     * @param symbol símbolo visual, {@code null} si no aplica
     */
    public Inmovil(String name, Color color, String symbol) {
        super(name, -1, -1, color, symbol);
    }
}
