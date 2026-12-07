package model;

import java.util.Objects;

/**
 * Représente un lieu (sommet du graphe) situé sur un campus de l'UTBM.
 * Les coordonnées (x, y) sont exprimées dans un repère normalisé [0.0, 1.0]
 * afin de rester indépendantes de la résolution de la Vue MVC.
 */
public class Lieu {

    private final String nom;
    private final Campus campus;
    private final double coordX;
    private final double coordY;

    public Lieu(String nom, Campus campus, double coordX, double coordY) {
        if (nom == null || nom.trim().isEmpty()) {
            throw new IllegalArgumentException("Le nom du lieu ne peut pas être vide.");
        }
        if (campus == null) {
            throw new IllegalArgumentException("Le campus du lieu ne peut pas être nul.");
        }
        if (coordX < 0.0 || coordY < 0.0) {
            throw new IllegalArgumentException("Les coordonnées d'un lieu doivent être positives.");
        }
        this.nom = nom.trim();
        this.campus = campus;
        this.coordX = coordX;
        this.coordY = coordY;
    }

    public String getNom() {
        return nom;
    }

    public Campus getCampus() {
        return campus;
    }

    public double getX() {
        return coordX;
    }

    public double getY() {
        return coordY;
    }

    @Override
    public String toString() {
        return nom + " (" + campus + ")";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        Lieu autre = (Lieu) o;
        return Objects.equals(nom, autre.nom) && campus == autre.campus;
    }

    @Override
    public int hashCode() {
        return Objects.hash(nom, campus);
    }
}
