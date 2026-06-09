package edu.eci.arsw.threadmatrixgame.model;

import java.awt.*;

/**
 * Clase base abstracta para todas las figuras del tablero.
 * Almacena posición (col, row), color y símbolo visual.
 * Define el comportamiento común de dibujo y detección de superposición.
 */
public abstract class Figure {

    private final String name;
    private volatile int col;
    private volatile int row;
    private final Color color;
    private final String symbol;

    /**
     * @param name   nombre identificador de la figura
     * @param col    columna inicial
     * @param row    fila inicial
     * @param color  color de relleno
     * @param symbol símbolo a mostrar en la celda, {@code null} si no aplica
     */
    public Figure(String name, int col, int row, Color color, String symbol) {
        this.name   = name;
        this.col    = col;
        this.row    = row;
        this.color  = color;
        this.symbol = symbol;
    }

    /** @return nombre de la figura */
    public String getName()   { return name; }

    /** @return columna actual */
    public int    getCol()    { return col; }

    /** @return fila actual */
    public int    getRow()    { return row; }

    /** @return color de la figura */
    public Color  getColor()  { return color; }

    /** @return símbolo visual, o {@code null} si no tiene */
    public String getSymbol() { return symbol; }

    /** @param col nueva columna */
    public void setCol(int col) { this.col = col; }

    /** @param row nueva fila */
    public void setRow(int row) { this.row = row; }

    /**
     * Indica si esta figura ocupa la misma celda que {@code other}.
     *
     * @param other figura con la que comparar
     * @return {@code true} si ambas están en la misma celda y no son la misma instancia
     */
    public boolean overlaps(Figure other) {
        return other != this && this.col == other.col && this.row == other.row;
    }

    /**
     * Dibuja la figura en el contexto gráfico dado.
     * Pinta el relleno de color, un borde blanco, el símbolo (si existe)
     * y la etiqueta con el nombre en la parte inferior de la celda.
     *
     * @param g        contexto gráfico 2D proporcionado por Swing
     * @param cellSize tamaño en píxeles de cada celda del tablero
     */
    public void draw(Graphics2D g, int cellSize) {
        int x = col * cellSize;
        int y = row * cellSize;

        g.setColor(color);
        g.fillRect(x + 1, y + 1, cellSize - 2, cellSize - 2);

        g.setColor(Color.WHITE);
        g.setStroke(new BasicStroke(2));
        g.drawRect(x + 1, y + 1, cellSize - 2, cellSize - 2);

        if (symbol != null) {
            g.setColor(Color.WHITE);
            g.setFont(new Font("Monospaced", Font.BOLD, 22));
            FontMetrics fm = g.getFontMetrics();
            int tx = x + (cellSize - fm.stringWidth(symbol)) / 2;
            int ty = y + (cellSize + fm.getAscent() - fm.getDescent()) / 2;
            g.drawString(symbol, tx, ty);
        }

        g.setColor(new Color(220, 220, 220));
        g.setFont(new Font("Monospaced", Font.BOLD, 8));
        FontMetrics fm = g.getFontMetrics();
        int nx = x + (cellSize - fm.stringWidth(name)) / 2;
        g.drawString(name, nx, y + cellSize - 3);
    }
}
