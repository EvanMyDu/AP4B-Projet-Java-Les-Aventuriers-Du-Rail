package model;

/**
 * Classe abstraite mère de toutes les cartes du jeu (Transport et Ticket).
 * Chaque carte reçoit un identifiant unique à sa création.
 */
public abstract class Carte {

    private static int compteur = 0;
    private final int id;

    protected Carte() {
        this.id = ++compteur;
    }

    public int getId() {
        return id;
    }

    @Override
    public abstract String toString();
}
