package edu.eci.arsw.threadmatrixgame;

import edu.eci.arsw.threadmatrixgame.model.*;
import edu.eci.arsw.threadmatrixgame.view.GameBoard;
import edu.eci.arsw.threadmatrixgame.view.GameFrame;

import javax.swing.SwingUtilities;
import java.util.List;
import java.util.Scanner;

/**
 * Punto de entrada de la aplicación ThreadMatrixGame.
 * Lee por consola la cantidad de cada tipo de figura,
 * construye el modelo y lanza la ventana en el Event Dispatch Thread (EDT).
 */
public class Main {

    /**
     * Solicita por consola el número de Agentes, Teléfonos y Muros,
     * crea las figuras, asigna el tablero a los actores y muestra la ventana.
     * Los hilos se inician al pulsar el botón Iniciar en {@link GameFrame}.
     *
     * @param args argumentos de línea de comandos (no utilizados)
     */
    public static void main(String[] args) {
        System.out.println("₥₳₮ⱤłӾ ₴ł₥ɄⱠ₳₮łØ₦");
        Scanner scanner = new Scanner(System.in);
        System.out.print("Introduzca el numero de Agentes: ");
        int numAgentes = scanner.nextInt();
        System.out.print("Introduzca el numero de Telefonos: ");
        int numTelefonos = scanner.nextInt();
        System.out.print("Introduzca el numero de Muros: ");
        int numMuros = scanner.nextInt();
        scanner.close();

        SwingUtilities.invokeLater(() -> {
            GameFrame frame = new GameFrame();
            List<Figure> figures = frame.getFigures();
            GameBoard board = frame.getBoard();

            figures.add(new Neo());
            for (int i = 0; i < numAgentes; i++)  figures.add(new Agente());
            for (int i = 0; i < numTelefonos; i++) figures.add(new Telefono());
            for (int i = 0; i < numMuros; i++)     figures.add(new Muro());

            for (Figure f : figures) {
                if (f instanceof Actor a) a.setBoard(board);
            }

            frame.setVisible(true);
        });
    }
}
