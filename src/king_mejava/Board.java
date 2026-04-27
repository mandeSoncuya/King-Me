package king_mejava;

import java.io.*;
import java.util.*;

public class Board implements Serializable {

    private Piece[][] board = new Piece[8][8];

    public Board() {
        init();
    }

    private void init() {
        for (int r = 0; r < 3; r++)
            for (int c = (r + 1) % 2; c < 8; c += 2)
                board[r][c] = new ManPiece(1, r, c);

        for (int r = 5; r < 8; r++)
            for (int c = (r + 1) % 2; c < 8; c += 2)
                board[r][c] = new ManPiece(2, r, c);
    }

    public Piece getPiece(int r, int c) {
        return board[r][c];
    }

    public void move(int r1, int c1, int r2, int c2) throws Exception {
        Piece p = board[r1][c1];
        if (p == null) throw new Exception("No piece selected");

        List<Move> valid = getValidMoves(r1, c1);

        boolean allowed = false;
        boolean isCapture = false;

        for (Move m : valid) {
            if (m.r == r2 && m.c == c2) {
                allowed = true;
                isCapture = Math.abs(r2 - r1) == 2;
                break;
            }
        }

        if (!allowed) throw new Exception("Invalid move");

        if (isCapture) {
            int mr = (r1 + r2) / 2;
            int mc = (c1 + c2) / 2;
            board[mr][mc] = null;
        }

        board[r2][c2] = p;
        board[r1][c1] = null;
        p.setPosition(r2, c2);

        // Keep track if piece became a king this turn
        boolean wasPromoted = promote(p); 

        // Turn ends immediately if promoted, otherwise check jumps
        if (isCapture && !wasPromoted) {
            recursiveJump(r2, c2);
        }
    }

    private void recursiveJump(int r, int c) {
        for (Move m : getValidMoves(r, c)) {
            if (Math.abs(m.r - r) == 2) {
                try {
                    move(r, c, m.r, m.c);
                    break;
                } catch (Exception ignored) {}
            }
        }
    }

    public List<Move> getValidMoves(int r, int c) {
        List<Move> list = new ArrayList<>();

        Piece p = board[r][c];
        if (p == null) return list;

        int[][] dir = {{1, 1}, {1, -1}, {-1, 1}, {-1, -1}};

        for (int[] d : dir) {
            int r1 = r + d[0];
            int c1 = c + d[1];

            // Standard Moves
            if (inBounds(r1, c1) && board[r1][c1] == null) {
                if (directionOK(p, d[0]))
                    list.add(new Move(r1, c1));
            }

            // Capturing Jumps
            int r2 = r + 2 * d[0];
            int c2 = c + 2 * d[1];
            int mr = r + d[0];
            int mc = c + d[1];

            if (inBounds(r2, c2)
                    && board[r2][c2] == null
                    && board[mr][mc] != null
                    && board[mr][mc].getPlayer() != p.getPlayer()) {
                
                // FIXED BUG: Missing direction check meant pieces could jump backwards
                if (directionOK(p, d[0])) { 
                    list.add(new Move(r2, c2));
                }
            }
        }
        return list;
    }

    private boolean directionOK(Piece p, int dr) {
        if (p.isKing()) return true;

        if (p.getPlayer() == 1 && dr == 1) return true;
        if (p.getPlayer() == 2 && dr == -1) return true;

        return false;
    }

    // Changed to return boolean to flag when promotion occurs
    private boolean promote(Piece p) {
        if (p.isKing()) return false;

        if (p.getPlayer() == 1 && p.getRow() == 7) {
            board[p.getRow()][p.getCol()] = new KingPiece(1, p.getRow(), p.getCol());
            return true;
        }

        if (p.getPlayer() == 2 && p.getRow() == 0) {
            board[p.getRow()][p.getCol()] = new KingPiece(2, p.getRow(), p.getCol());
            return true;
        }
        
        return false;
    }

    public int checkWin() {
        boolean p1 = false, p2 = false;

        for (Piece[] row : board)
            for (Piece p : row)
                if (p != null) {
                    if (p.getPlayer() == 1) p1 = true;
                    else p2 = true;
                }

        if (!p1) return 2;
        if (!p2) return 1;
        return 0;
    }

    private boolean inBounds(int r, int c) {
        return r >= 0 && r < 8 && c >= 0 && c < 8;
    }

    // =========================
    // SAVE / LOAD FEATURE
    // =========================
    public void saveGame(String filename) throws IOException {
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(filename))) {
            out.writeObject(this);
        }
    }

    public static Board loadGame(String filename) throws IOException, ClassNotFoundException {
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(filename))) {
            return (Board) in.readObject();
        }
    }
}