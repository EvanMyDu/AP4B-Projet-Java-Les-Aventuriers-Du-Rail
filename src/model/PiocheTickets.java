package model;

import java.util.ArrayList;
import java.util.List;

/**
 * Gère la pioche des cartes tickets d'objectif.
 */
public class PiocheTickets extends Pioche<CarteTicket> {

    public PiocheTickets() {
        super();
    }

    public PiocheTickets(List<CarteTicket> tickets) {
        super(tickets);
    }

    public List<CarteTicket> piocherTickets(int nbTickets) {
        if (nbTickets < 0) {
            throw new IllegalArgumentException("Le nombre de tickets à piocher doit être positif.");
        }
        List<CarteTicket> ticketsPioches = new ArrayList<>();
        int nbReel = Math.min(nbTickets, this.getNbCartesRestantes());
        for (int i = 0; i < nbReel; i++) {
            ticketsPioches.add(this.piocher());
        }
        return ticketsPioches;
    }

    public List<CarteTicket> piocherTroisTickets() {
        return piocherTickets(3);
    }

    public void remettreSousLaPioche(List<CarteTicket> rejetes) {
        if (rejetes != null && !rejetes.isEmpty()) {
            listeCartes.addAll(rejetes);
        }
    }
}
