package game.view;

import game.controller.GameActionListener;
import game.model.Board;

/**
 * A game view is a class that can display the game to the user. For both CLI and GUI
 */
public interface GameView {
        /**
        * Display the game to the user.
        */
        void displayBoard(Board board);

        /**
         * Display a message to the user. For example "Wrong move", "You won"
         */
        void showMessage(String message);

        /**
         * Display the menu to the user. For example "1. New game", "2. Load game", "3. Exit"
         */
        void showMenu();

        /**
         * Get user input. For example "Move" or "Back" or "Exit"
         */
        String getUserInput();

        /**
         * Clear the screen. For CLI, we can use ANSI escape codes to clear the console.
         * For GUI, we can simply refresh the window.
         */
        void clearScreen();

        /**
         * Set the action listener for the view. This allows the view to notify the controller when the user performs an action, such as making a move or requesting an undo.
         * @param listener The GameActionListener that will handle user actions.
         */
        void setActionListener(GameActionListener listener);
        /**
         * Start the game view. This method can be used to initialize any necessary resources and begin the main loop for user interaction.
         */
        void start();
}
