package game.model;

import java.util.Stack;

/**
 * The move history keeps track of all the moves made in the game. It allows players to undo and redo moves.
 */
public class MoveHistory {
    private final Stack<Move> pastMoves; //stos ponieważ każdy nowy wpis daje na "górę", ułatwienie do pracy nad undo move

    public MoveHistory(){
        pastMoves = new Stack<>();
    }


    public void addMove(Move move){
        pastMoves.push(move);
    }

    /**
     * Undoes the last move made. If there are no moves to undo, it returns null (or could throw an exception, depending on how we want to handle the situation when there are no moves to undo).
     * @return The last move that was undone, or null if there are no moves to undo.
     */
    public Move undoMove(){
        if(!pastMoves.isEmpty()){
            return pastMoves.pop();
        }
        return null; //throw new IllegalStateException("No moves to undo.");
    }

}
