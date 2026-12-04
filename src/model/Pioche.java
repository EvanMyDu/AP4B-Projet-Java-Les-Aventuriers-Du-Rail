package model;
import java.util.ArrayList;
import java.util.List;
import java.util.Collections;

//Début de la liste = haut de la pioche
public abstract class Pioche<T extends Carte> {
    protected final List<T> listeCartes = new ArrayList<>();

    protected Pioche(){}

    protected Pioche(List<T> liste){
        listeCartes.addAll(liste);
    }

    protected void ajouterCarte(T carte){
        listeCartes.add(carte);
    }

    protected void ajouterCartes(List<T> liste){
        listeCartes.addAll(liste);
    }
    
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
