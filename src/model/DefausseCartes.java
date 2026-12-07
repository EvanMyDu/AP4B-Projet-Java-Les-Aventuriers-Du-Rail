package model;

import java.util.ArrayList;
import java.util.List;

/**
 * Représente la défausse des cartes transport utilisées ou renouvelées.
 */
public class DefausseCartes {

    private final List<CarteTransport> cartesDefaussees = new ArrayList<>();

    public void ajouterCarte(CarteTransport carte) {
        if (carte != null) {
            cartesDefaussees.add(carte);
        }
    }

    public void ajouterCartes(List<CarteTransport> cartes) {
        if (cartes != null) {
            for (CarteTransport carte : cartes) {
                if (carte != null) {
                    cartesDefaussees.add(carte);
                }
            }
        }
    }

    public List<CarteTransport> viderDefausse() {
        List<CarteTransport> copie = new ArrayList<>(cartesDefaussees);
        cartesDefaussees.clear();
        return copie;
    }

    public int getNbCartes() {
        return cartesDefaussees.size();
    }

    public int getNbCartesNonJoker() {
        int count = 0;
        for (CarteTransport carte : cartesDefaussees) {
            if (!carte.estJoker()) {
                count++;
            }
        }
        return count;
    }
}
