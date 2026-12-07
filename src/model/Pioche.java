package model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Classe abstraite générique représentant une pioche de cartes.
 * L'index 0 représente le sommet de la pioche.
 */
public abstract class Pioche<T extends Carte> {

    protected final List<T> listeCartes = new ArrayList<>();

    protected Pioche() {
    }

    protected Pioche(List<T> liste) {
        if (liste != null) {
            listeCartes.addAll(liste);
        }
    }

    protected void ajouterCarte(T carte) {
        if (carte != null) {
            listeCartes.add(carte);
        }
    }

    protected void ajouterCartes(List<T> liste) {
        if (liste != null) {
            for (T carte : liste) {
                if (carte != null) {
                    listeCartes.add(carte);
                }
            }
        }
    }

    public void melanger() {
        Collections.shuffle(listeCartes);
    }

    public int getNbCartesRestantes() {
        return listeCartes.size();
    }

    public boolean estVide() {
        return listeCartes.isEmpty();
    }

    /**
     * Retire et renvoie la carte située au sommet de la pioche, ou null si elle est vide.
     */
    public T piocher() {
        if (listeCartes.isEmpty()) {
            return null;
        }
        return listeCartes.remove(0);
    }
}
