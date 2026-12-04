package model;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Représente la carte du jeu (les pôles du campus UTBM et les voies qui les relient).
 * Gère la topologie du réseau, l'accès aux liaisons et la vérification des règles de disponibilité (voies simples et doubles).
 */
public class Plateau {

    // ==========================================
    // ATTRIBUTS
    // ==========================================
    private final int dimensionX;
    private final int dimensionY;
    private final List<Lieu> lieux;
    private final List<Liaison> liaisons;

    // ==========================================
    // CONSTRUCTEURS
    // ==========================================
    public Plateau(int dimensionX, int dimensionY) {
        this.dimensionX = dimensionX;
        this.dimensionY = dimensionY;
        this.lieux = new ArrayList<>();
        this.liaisons = new ArrayList<>();
    }

    // ==========================================
    // MÉTHODES DE GESTION DU RÉSEAU
    // ==========================================
    public void ajouterLieu(Lieu lieu) {
        if (lieu != null && !this.lieux.contains(lieu)) {
            this.lieux.add(lieu);
        }
    }

    public void ajouterLiaison(Liaison liaison) {
        if (liaison != null && !this.liaisons.contains(liaison)) {
            this.liaisons.add(liaison);
            ajouterLieu(liaison.getLieu1());
            ajouterLieu(liaison.getLieu2());
        }
    }

    /**
     * Recherche toutes les liaisons existantes entre deux lieux donnés.
     * Renvoie 1 élément pour une voie simple, 2 pour une voie double, ou une liste vide si non adjacents.
     */
    public List<Liaison> getLiaisons(Lieu l1, Lieu l2) {
        if (l1 == null || l2 == null) {
            return Collections.emptyList();
        }
        List<Liaison> result = new ArrayList<>();
        for (Liaison l : this.liaisons) {
            if (l.relie(l1, l2)) {
                result.add(l);
            }
        }
        return result;
    }

    /**
     * Vérifie si une liaison donnée est intrinsèquement libre (aucun propriétaire).
     */
    public boolean estLiaisonLibre(Liaison liaison) {
        return liaison != null && !liaison.estPrise();
    }

    /**
     * Vérifie si un joueur donné peut légalement revendiquer cette liaison selon les règles officielles :
     * 1. La liaison ciblée doit être libre.
     * 2. Règle des voies doubles : un joueur ne peut JAMAIS posséder les deux voies reliant deux mêmes lieux.
     * 3. Règle 2-3 joueurs : si la partie compte 2 ou 3 joueurs et qu'une voie parallèle est déjà prise, la seconde devient inaccessible.
     */
    public boolean estLiaisonRevendicable(Liaison liaison, Joueur joueur, int nbJoueurs) {
        if (liaison == null || joueur == null || !estLiaisonLibre(liaison)) {
            return false;
        }

        // Récupération de toutes les voies parallèles entre ces deux lieux
        List<Liaison> paralleles = getLiaisons(liaison.getLieu1(), liaison.getLieu2());

        for (Liaison autre : paralleles) {
            if (autre == liaison) {
                continue;
            }
            if (autre.estPrise()) {
                // Règle 1 : interdiction formelle pour un même joueur de prendre les deux voies
                if (joueur.equals(autre.getProprietaire())) {
                    return false;
                }
                // Règle 2 : à 2 ou 3 joueurs, dès qu'une voie est occupée, la jumelle est fermée
                if (nbJoueurs <= 3) {
                    return false;
                }
            }
        }

        return true;
    }

    /**
     * Retrouve un lieu par son nom (insensible à la casse).
     */
    public Lieu getLieuParNom(String nom) {
        for (Lieu l : this.lieux) {
            if (l.getNom().equalsIgnoreCase(nom)) {
                return l;
            }
        }
        return null;
    }

    // ==========================================
    // GETTERS
    // ==========================================
    public int getDimensionX() {
        return dimensionX;
    }

    public int getDimensionY() {
        return dimensionY;
    }

    public List<Lieu> getLieux() {
        return Collections.unmodifiableList(lieux);
    }

    public List<Liaison> getLiaisons() {
        return Collections.unmodifiableList(liaisons);
    }
}
