package king_mejava;


public class ManPiece extends Piece {

    public ManPiece(int player, int row, int col) {
        super(player, row, col);
    }

    @Override
    public boolean isKing() {
        return false;
    }
}