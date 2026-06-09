package edu.eci.arsw.threadmatrixgame.model;

import java.awt.Color;

/**
 * Figura estática de color rojo.
 * Representa el objetivo que {@link Neo} debe alcanzar para ganar.
 * Actúa como muro para los {@link Agente}: estos no pueden atravesarla.
 */
public class Telefono extends Inmovil {

    /** Crea un teléfono con color rojo y sin símbolo. */
    public Telefono() {
        super("Telefono", Color.RED, null);
    }
}
