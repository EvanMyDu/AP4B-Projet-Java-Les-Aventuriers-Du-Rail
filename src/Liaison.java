import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Représente un tronçon de voie ferrée / route reliant deux lieux du réseau UTBM.
 * Les voies doubles entre deux mêmes lieux sont modélisées par deux instances distinctes de Liaison.
 */
public class Liaison {

    // ==========================================
    // ATTRIBUTS
    // ==========================================
    private final Lieu lieu1;
    private final Lieu lieu2;
    private final int longueur;
    private final TypeTransport typeTransport;
    private final int pointsAttribues;
    private Joueur proprietaire; // null tant que la liaison est libre

    // ==========================================
    // CONSTRUCTEUR
    // ==========================================
    /**
     * Initialise une liaison entre deux lieux avec sa longueur et son type de transport.
     * Les points attribués sont calculés selon le barème officiel des règles.
     */
    public Liaison(Lieu lieu1, Lieu lieu2, int longueur, TypeTransport typeTransport) {
        if (lieu1 == null || lieu2 == null) {
            throw new IllegalArgumentException("Une liaison doit relier deux lieux non nuls.");
        }
        if (lieu1.equals(lieu2)) {
            throw new IllegalArgumentException("Une liaison ne peut pas relier un lieu à lui-même.");
        }
        if (longueur < 1 || longueur > 6) {
            throw new IllegalArgumentException("La longueur d'une liaison doit être comprise entre 1 et 6 cases.");
        }
        if (typeTransport == null) {
            throw new IllegalArgumentException("Le type de transport ne peut pas être nul.");
        }

        this.lieu1 = lieu1;
        this.lieu2 = lieu2;
        this.longueur = longueur;
        this.typeTransport = typeTransport;
        this.pointsAttribues = calculerPointsSelonLongueur(longueur);
        this.proprietaire = null;
    }

    // ==========================================
    // MÉTHODES MÉTIER
    // ==========================================

    /**
     * Indique si la liaison a déjà été revendiquée par un joueur.
     * @return true si un propriétaire est attribué, false sinon.
     */
    public boolean estPrise() {
        return this.proprietaire != null;
    }

    /**
     * Attribue la liaison à un joueur lors de sa revendication.
     * @param j Le joueur qui prend possession de la liaison.
     */
    public void attribuerA(Joueur j) {
        if (j == null) {
            throw new IllegalArgumentException("Le joueur propriétaire ne peut pas être nul.");
        }
        if (this.estPrise()) {
            throw new IllegalStateException("Cette liaison est déjà occupée par " + this.proprietaire.getPseudo());
        }
        this.proprietaire = j;
    }

    /**
     * Vérifie si la liaison connecte un lieu donné.
     */
    public boolean relie(Lieu lieu) {
        return this.lieu1.equals(lieu) || this.lieu2.equals(lieu);
    }

    /**
     * Vérifie si cette liaison relie exactement les deux lieux spécifiés (sans ordre d'orientation).
     */
    public boolean relie(Lieu l1, Lieu l2) {
        return (this.lieu1.equals(l1) && this.lieu2.equals(l2)) ||
               (this.lieu1.equals(l2) && this.lieu2.equals(l1));
    }

    /**
     * Renvoie le sommet opposé à un lieu donné sur cette liaison.
     */
    public Lieu getAutreExtremite(Lieu lieu) {
        if (this.lieu1.equals(lieu)) {
            return this.lieu2;
        } else if (this.lieu2.equals(lieu)) {
            return this.lieu1;
        }
        throw new IllegalArgumentException("Le lieu spécifié n'appartient pas à cette liaison.");
    }

    /**
     * Barème officiel des points attribués selon la longueur de la route :
     * 1 case = 1 pt, 2 cases = 2 pts, 3 cases = 4 pts, 4 cases = 7 pts, 5 cases = 10 pts, 6 cases = 15 pts.
     */
    public static int calculerPointsSelonLongueur(int longueur) {
        switch (longueur) {
            case 1: return 1;
            case 2: return 2;
            case 3: return 4;
            case 4: return 7;
            case 5: return 10;
            case 6: return 15;
            default: return 0;
        }
    }

    // ==========================================
    // GETTERS
    // ==========================================
    public Lieu getLieu1() {
        return lieu1;
    }

    public Lieu getLieu2() {
        return lieu2;
    }

    public int getLongueur() {
        return longueur;
    }

    public TypeTransport getTypeTransport() {
        return typeTransport;
    }

    public int getPointsAttribues() {
        return pointsAttribues;
    }

    public Joueur getProprietaire() {
        return proprietaire;
    }

    @Override
    public String toString() {
        return "Liaison [" + lieu1.getNom() + " <-> " + lieu2.getNom() + 
               " | L=" + longueur + " | " + typeTransport + 
               " | " + (estPrise() ? "Prise par " + proprietaire.getPseudo() : "Libre") + "]";
    }
}
