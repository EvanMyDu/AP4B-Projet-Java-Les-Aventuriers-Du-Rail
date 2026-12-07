package model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Gère la pioche des cartes transport, les 5 cartes face visible,
 * le recyclage automatique de la défausse et la règle des 3 Jokers visibles.
 */
public class PiocheCartes extends Pioche<CarteTransport> {

    public static final int NB_CARTES_VISIBLES = 5;
    public static final int NB_CARTES_JOKER_VISIBLES = 3;

    private final List<CarteTransport> cartesVisibles = new ArrayList<>();
    private final DefausseCartes defausse;

    public PiocheCartes(DefausseCartes defausse) {
        super();
        if (defausse == null) {
            throw new IllegalArgumentException("La défausse ne peut pas être nulle.");
        }
        this.defausse = defausse;
    }

    public PiocheCartes(DefausseCartes defausse, List<CarteTransport> cartes) {
        super(cartes);
        if (defausse == null) {
            throw new IllegalArgumentException("La défausse ne peut pas être nulle.");
        }
        this.defausse = defausse;
    }

    public List<CarteTransport> getCartesVisibles() {
        return Collections.unmodifiableList(cartesVisibles);
    }

    public void recyclerDefausse() {
        if (defausse.getNbCartes() > 0) {
            listeCartes.addAll(defausse.viderDefausse());
            melanger();
        }
    }

    private void ajouterVisible(int index) {
        if (peutPiocherAveugle()) {
            CarteTransport carte = piocherAveugle();
            if (carte != null) {
                cartesVisibles.add(Math.min(index, cartesVisibles.size()), carte);
            }
        }
    }

    /**
     * Complète la rangée visible jusqu'à 5 cartes tant que la pioche ou la défausse contient des cartes.
     */
    public void ajouterVisibles() {
        while (cartesVisibles.size() < NB_CARTES_VISIBLES && peutPiocherAveugle()) {
            CarteTransport carte = piocherAveugle();
            if (carte != null) {
                cartesVisibles.add(carte);
            }
        }
    }

    public boolean peutPiocherAveugle() {
        return !estVide() || defausse.getNbCartes() > 0;
    }

    /**
     * Indique s'il existe au moins une 2e carte légalement piochable
     * (soit à l'aveugle, soit une carte visible qui n'est pas un Joker).
     */
    public boolean peutPiocherDeuxiemeCarte() {
        if (peutPiocherAveugle()) {
            return true;
        }
        for (CarteTransport c : cartesVisibles) {
            if (!c.estJoker()) {
                return true;
            }
        }
        return false;
    }

    public CarteTransport piocherAveugle() {
        if (estVide() && defausse.getNbCartes() > 0) {
            recyclerDefausse();
        }
        if (estVide()) {
            return null;
        }
        return piocher();
    }

    public CarteTransport piocherVisible(int index) {
        if (index < 0 || index >= cartesVisibles.size()) {
            throw new IndexOutOfBoundsException("Index de carte visible invalide : " + index);
        }
        CarteTransport c = cartesVisibles.remove(index);
        ajouterVisible(index);
        verifierEtRenouvelerSiTroisJokers();
        return c;
    }

    /**
     * Si 3 cartes visibles ou plus sont des Jokers, défausse les cartes visibles
     * et en pioche de nouvelles, tout en évitant une boucle infinie en fin de paquet.
     */
    public void verifierEtRenouvelerSiTroisJokers() {
        int tentatives = 0;
        final int MAX_TENTATIVES = 20;

        while (compterJokersVisibles() >= NB_CARTES_JOKER_VISIBLES) {
            int nbCartesDispo = cartesVisibles.size() + getNbCartesRestantes() + defausse.getNbCartes();
            int nbVisiblesCible = Math.min(NB_CARTES_VISIBLES, nbCartesDispo);
            int minNonJokersRequis = nbVisiblesCible - (NB_CARTES_JOKER_VISIBLES - 1);

            if (compterTotalNonJokersDisponibles() < minNonJokersRequis || tentatives >= MAX_TENTATIVES) {
                break;
            }

            defausse.ajouterCartes(cartesVisibles);
            cartesVisibles.clear();
            ajouterVisibles();
            tentatives++;
        }
    }

    private int compterJokersVisibles() {
        int compteur = 0;
        for (CarteTransport carte : cartesVisibles) {
            if (carte.estJoker()) {
                compteur++;
            }
        }
        return compteur;
    }

    private int compterTotalNonJokersDisponibles() {
        int nonJokers = defausse.getNbCartesNonJoker();
        for (CarteTransport carte : cartesVisibles) {
            if (!carte.estJoker()) {
                nonJokers++;
            }
        }
        for (CarteTransport carte : listeCartes) {
            if (!carte.estJoker()) {
                nonJokers++;
            }
        }
        return nonJokers;
    }
}
