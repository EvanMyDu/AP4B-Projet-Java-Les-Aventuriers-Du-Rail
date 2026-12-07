package model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Représente la carte du jeu (les lieux des campus UTBM et les liaisons qui les relient).
 * Gère la topologie du réseau et la vérification des règles de disponibilité (voies simples et doubles).
 */
public class Plateau {

    private final List<Lieu> lieux;
    private final List<Liaison> liaisons;

    public Plateau() {
        this.lieux = new ArrayList<>();
        this.liaisons = new ArrayList<>();
    }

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
     * Recherche toutes les liaisons existantes entre deux lieux donnés
     * (1 élément pour une voie simple, 2 pour une voie double).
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

    public boolean estLiaisonLibre(Liaison liaison) {
        return liaison != null && !liaison.estPrise();
    }

    /**
     * Vérifie si un joueur donné peut légalement revendiquer cette liaison selon les règles officielles :
     * 1. La liaison appartient au plateau et est libre.
     * 2. Un même joueur ne peut jamais posséder les deux voies parallèles entre deux lieux.
     * 3. À 2 ou 3 joueurs, si une voie parallèle est déjà prise, la seconde est bloquée.
     */
    public boolean estLiaisonRevendicable(Liaison liaison, Joueur joueur, int nbJoueurs) {
        if (liaison == null || joueur == null || !this.liaisons.contains(liaison) || !estLiaisonLibre(liaison)) {
            return false;
        }

        List<Liaison> paralleles = getLiaisons(liaison.getLieu1(), liaison.getLieu2());
        for (Liaison autre : paralleles) {
            if (autre == liaison) {
                continue;
            }
            if (autre.estPrise()) {
                if (joueur.equals(autre.getProprietaire())) {
                    return false;
                }
                if (nbJoueurs <= 3) {
                    return false;
                }
            }
        }

        return true;
    }

    public Lieu getLieuParNom(String nom) {
        if (nom == null) {
            return null;
        }
        for (Lieu l : this.lieux) {
            if (l.getNom().equalsIgnoreCase(nom)) {
                return l;
            }
        }
        return null;
    }

    public List<Lieu> getLieux() {
        return Collections.unmodifiableList(lieux);
    }

    public List<Liaison> getLiaisons() {
        return Collections.unmodifiableList(liaisons);
    }
}
