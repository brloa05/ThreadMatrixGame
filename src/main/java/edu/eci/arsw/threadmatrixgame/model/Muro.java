package edu.eci.arsw.threadmatrixgame.model;

import java.awt.Color;

/**
 * Figura estática que actúa como obstáculo infranqueable para todos los actores.
 * Se identifica visualmente con el símbolo {@code #} sobre fondo gris oscuro.
 */
public class Muro extends Inmovil {

    /** Crea un muro con color gris oscuro y símbolo {@code #}. */
    public Muro() {
        super("Muro", new Color(60, 60, 60), "#");
    }
}
