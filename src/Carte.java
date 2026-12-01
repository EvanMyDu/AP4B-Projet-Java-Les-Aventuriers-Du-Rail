public abstract class Carte {
    private static int compteur = 0;
    private final int id;

    protected Carte(){
        id = compteur++;
    }

    public int getId(){
        return id;
    }
    
    public abstract void afficherInfo();
}
