package king_mejava;

import java.io.*;

public class SaveManager {

    public static void save(Board b){
        try(ObjectOutputStream o = new ObjectOutputStream(new FileOutputStream("save.dat"))){
            o.writeObject(b);
        }catch(Exception ignored){}
    }

    public static Board load(){
        try(ObjectInputStream i = new ObjectInputStream(new FileInputStream("save.dat"))){
            return (Board)i.readObject();
        }catch(Exception e){
            return null;
        }
    }
}