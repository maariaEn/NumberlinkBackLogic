package game.model;

import game.view.CLIView;

/**
 * Klasa testująca solver.
 */
public class SolverRunner {
    public static void main(String[] args) {
        System.out.println("= Test solvera =");

        //Parametry
        Board board = new Board(3, 3);

        board.setTile(0, 2, TileColor.RED, true);
        board.setTile(0, 0, TileColor.RED, true);

        board.setTile(2, 0, TileColor.BLUE, true);
        board.setTile(2, 2, TileColor.BLUE, true);

        CLIView view = new CLIView();
        System.out.println("\n- Plansza startowa -");
        view.displayBoard(board);

        Solver solver = new Solver(board);
        boolean isSolved = solver.solve();

        if (isSolved) {
            System.out.println("\n- Solver rozwiązał planszę");
            view.displayBoard(board);
        } else {
            System.out.println("\n- Błąd - solver zawiódł-");
        }
    }
}