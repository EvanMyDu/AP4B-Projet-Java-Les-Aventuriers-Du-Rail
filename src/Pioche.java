import java.util.ArrayList;
import java.util.Collections;

//Début de la liste = haut de la pioche
public abstract class Pioche<T extends Carte> {
    protected final ArrayList<T> listeCartes = new ArrayList<>();

    public void melanger(){
        Collections.shuffle(listeCartes);
    }
    

    public int getNbCartesRestantes(){
        return listeCartes.size();
    }


    public boolean estVide(){
        return listeCartes.isEmpty();
    }

//Note: pense a gérer l'erreur
    public T piocher() {
        if (listeCartes.isEmpty()){
            throw new IllegalStateException("La pioche est vide");      
        }
        return listeCartes.removeFirst();
    }


}
