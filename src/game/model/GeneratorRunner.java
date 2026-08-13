package game.model;

/**
 * Klasa testująca generator.
 */

public class GeneratorRunner {
    public static void main(String[] args) {
        System.out.println("Start symulacji\n");

        Generator generator = new Generator();

        // Parametry testów
        Board board = generator.generateAuto(6, 6, 5);

        if (board != null) {
            System.out.println("\nSUKCES");
        } else {
            System.out.println("\nBŁĄD - (nie udało się w 50 próbach)");
        }
    }
}