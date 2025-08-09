package server.core;

public class ConnectionContext {
    private String username;     // بعد از login ست می‌شود
    private String currentBoard; // بعد از view_board ست می‌شود

    public String getUsername() { return username; }
    public void setUsername(String u) { this.username = u; }

    public String getCurrentBoard() { return currentBoard; }
    public void setCurrentBoard(String b) { this.currentBoard = b; }
}
