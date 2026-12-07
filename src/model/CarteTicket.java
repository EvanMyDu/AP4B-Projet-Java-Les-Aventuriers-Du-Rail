package model;

import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.List;
import java.util.Queue;
import java.util.Set;

/**
 * Représente un ticket d'objectif reliant deux lieux du réseau UTBM.
 */
public class CarteTicket extends Carte {

    private final int points;
    private boolean estComplete;
    private final Lieu lieuDepart;
    private final Lieu lieuArrivee;

    public CarteTicket(int points, Lieu lieuDepart, Lieu lieuArrivee) {
        super();
        if (points <= 0) {
            throw new IllegalArgumentException("La valeur en points d'un ticket doit être strictement positive.");
        }
        if (lieuDepart == null || lieuArrivee == null) {
            throw new IllegalArgumentException("Les lieux de départ et d'arrivée ne peuvent pas être nuls.");
        }
        if (lieuDepart.equals(lieuArrivee)) {
            throw new IllegalArgumentException("Le lieu de départ ne peut pas être identique au lieu d'arrivée.");
        }
        this.points = points;
        this.estComplete = false;
        this.lieuDepart = lieuDepart;
        this.lieuArrivee = lieuArrivee;
    }

    public Lieu getLieuDepart() {
        return lieuDepart;
    }

    public Lieu getLieuArrivee() {
        return lieuArrivee;
    }

    public int getPoints() {
        return points;
    }

    public boolean EstComplete() {
        return estComplete;
    }

    /**
     * Vérifie par parcours en largeur (BFS) si les liaisons possédées par un joueur
     * relient lieuDepart et lieuArrivee.
     */
    public boolean verifierAccomplissement(List<Liaison> liaisons) {
        if (liaisons == null || liaisons.isEmpty()) {
            this.estComplete = false;
            return false;
        }

        Queue<Lieu> fileAExplorer = new ArrayDeque<>();
        Set<Lieu> lieuxVisites = new HashSet<>();

        fileAExplorer.add(this.lieuDepart);
        lieuxVisites.add(this.lieuDepart);

        while (!fileAExplorer.isEmpty()) {
            Lieu lieuActuel = fileAExplorer.poll();

            for (Liaison liaison : liaisons) {
                if (liaison.relie(lieuActuel)) {
                    Lieu voisin = liaison.getAutreExtremite(lieuActuel);

                    if (voisin.equals(this.lieuArrivee)) {
                        this.estComplete = true;
                        return true;
                    }

                    if (!lieuxVisites.contains(voisin)) {
                        lieuxVisites.add(voisin);
                        fileAExplorer.add(voisin);
                    }
                }
            }
        }

        this.estComplete = false;
        return false;
    }

    @Override
    public String toString() {
        return "Ticket #" + getId() + " [" + lieuDepart.getNom() + " -> " + lieuArrivee.getNom()
                + " | " + points + " pts | " + (estComplete ? "Accompli" : "En cours") + "]";
    }
}
