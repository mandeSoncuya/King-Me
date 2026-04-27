package king_mejava;


public class KingPiece extends Piece {

    public KingPiece(int player, int row, int col) {
        super(player, row, col);
    }

    @Override
    public boolean isKing() {
        return true;
    }
}