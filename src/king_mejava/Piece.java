package king_mejava;


public abstract class Piece {
    private int player;
    private int row, col;

    public Piece(int player, int row, int col) {
        this.player = player;
        this.row = row;
        this.col = col;
    }

    public int getPlayer() { return player; }
    public int getRow() { return row; }
    public int getCol() { return col; }

    public void setPosition(int r, int c) {
        this.row = r;
        this.col = c;
    }

    public abstract boolean isKing();
}