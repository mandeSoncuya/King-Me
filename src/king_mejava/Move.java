package king_mejava;

import java.io.Serializable;

public class Move implements Serializable {
    int r,c;
    public Move(int r,int c){
        this.r=r; this.c=c;
    }
}