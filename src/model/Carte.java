package model;
public abstract class Carte {
    private static int compteur = 0;
    private final int id;

    protected Carte(){
        id = compteur++ + 1;
    }

    public int getId(){
        return id;
    }
    
    public abstract void afficherInfos();
}
