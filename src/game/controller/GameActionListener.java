package game.controller;

public interface GameActionListener {
    // Podstawa rozgrywki
    void onMoveRequested(int r1, int c1, int r2, int c2);
    void onUndoRequested();
    void onResetRequested();
    void onExitRequested();

    // Funkcjonalość obsługi plików
    void onGenerateRequested(int difficulty);
    void onSaveRequested(String filePath);
    void onLoadRequested(String filePath);
    void onHintRequested();
    void onPrintRequested(String filePath);
}