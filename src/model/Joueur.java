package model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Représente un participant de la partie.
 * Gère sa réserve de pions, son score en direct, sa main de cartes transport,
 * ses tickets d'objectif et ses liaisons conquises.
 */
public class Joueur {

    public static final int NB_PIONS_DEPART = 45;

    private final String pseudo;
    private final String couleur;
    private int score;
    private int nbPionsRestants;

    private final List<CarteTransport> cartesEnMain;
    private final List<CarteTicket> tickets;
    private final List<Liaison> routesPossedees;

    private final List<CarteTicket> ticketsEnAttente; // Tickets proposés mais pas encore validés
    private int minTicketsAConserver; // Nombre minimum de tickets à conserver lors de la validation

    public Joueur(String pseudo, String couleur) {
        if (pseudo == null || pseudo.trim().isEmpty()) {
            throw new IllegalArgumentException("Le pseudo du joueur ne peut pas être vide.");
        }
        if (couleur == null || couleur.trim().isEmpty()) {
            throw new IllegalArgumentException("La couleur du joueur ne peut pas être vide.");
        }

        this.pseudo = pseudo.trim();
        this.couleur = couleur.trim();
        this.score = 0;
        this.nbPionsRestants = NB_PIONS_DEPART;

        this.cartesEnMain = new ArrayList<>();
        this.tickets = new ArrayList<>();
        this.routesPossedees = new ArrayList<>();

        this.ticketsEnAttente = new ArrayList<>();
        this.minTicketsAConserver = 0;
    }

    /**
     * Ajoute une carte transport en main (appelé par Partie).
     */
    void ajouterCarteEnMain(CarteTransport carte) {
        if (carte != null) {
            this.cartesEnMain.add(carte);
        }
    }

    /**
     * Place des tickets en attente de validation (4 au départ avec min=2, ou jusqu'à 3 en cours de jeu avec min=1).
     */
    public void proposerTickets(List<CarteTicket> proposes, int minAConserver) {
        if (proposes == null) {
            throw new IllegalArgumentException("La liste des tickets proposés ne peut pas être nulle.");
        }
        if (!this.ticketsEnAttente.isEmpty()) {
            throw new IllegalStateException("Ce joueur a déjà des tickets en attente de validation.");
        }
        this.ticketsEnAttente.addAll(proposes);
        this.minTicketsAConserver = Math.min(minAConserver, proposes.size());
    }

    /**
     * Valide les tickets conservés par le joueur et renvoie les tickets rejetés.
     */
    public List<CarteTicket> validerChoixTickets(List<CarteTicket> choisis) {
        if (this.ticketsEnAttente.isEmpty()) {
            throw new IllegalStateException("Aucun ticket en attente pour ce joueur.");
        }
        if (choisis == null || choisis.size() < this.minTicketsAConserver) {
            throw new IllegalArgumentException("Il faut conserver au moins " + this.minTicketsAConserver + " ticket(s).");
        }

        List<CarteTicket> rejetes = new ArrayList<>(this.ticketsEnAttente);
        for (CarteTicket ticket : choisis) {
            if (!rejetes.remove(ticket)) {
                throw new IllegalArgumentException("Le ticket sélectionné ne fait pas partie du tirage ou est en doublon.");
            }
        }

        this.tickets.addAll(choisis);
        this.ticketsEnAttente.clear();
        this.minTicketsAConserver = 0;
        return rejetes;
    }

    /**
     * Pose des pions sur une liaison selon les règles officielles :
     * - liaison libre et assez de pions ;
     * - exactement liaison.getLongueur() cartes distinctes présentes dans la main ;
     * - si liaison colorée : cartes du type requis ou Jokers ;
     * - si liaison NEUTRE (grise) : toutes les cartes non-Joker doivent être du même type.
     */
    boolean poserPions(Liaison liaison, List<CarteTransport> cartesPayees) {
        if (liaison == null || cartesPayees == null) {
            return false;
        }
        if (liaison.estPrise()) {
            return false;
        }
        if (this.nbPionsRestants < liaison.getLongueur()) {
            return false;
        }
        if (cartesPayees.size() != liaison.getLongueur()) {
            return false;
        }

        // Vérification que le joueur détient bien chaque carte (anti-doublons)
        List<CarteTransport> mainTemporaire = new ArrayList<>(this.cartesEnMain);
        for (CarteTransport c : cartesPayees) {
            if (c == null || !mainTemporaire.remove(c)) {
                return false;
            }
        }

        // Vérification de la compatibilité des types de transport (liaisons colorées et neutres)
        if (!verifierCompatibiliteCartes(liaison, cartesPayees)) {
            return false;
        }

        // Déduction des cartes et des pions
        for (CarteTransport c : cartesPayees) {
            this.cartesEnMain.remove(c);
        }
        this.nbPionsRestants -= liaison.getLongueur();

        // Attribution de la liaison et ajout immédiat des points de route
        liaison.attribuerA(this);
        this.routesPossedees.add(liaison);
        this.score += liaison.getPointsAttribues();

        return true;
    }

    private boolean verifierCompatibiliteCartes(Liaison liaison, List<CarteTransport> cartesPayees) {
        if (liaison.estNeutre()) {
            TypeTransport typeChoisi = null;
            for (CarteTransport c : cartesPayees) {
                if (!c.estJoker()) {
                    if (typeChoisi == null) {
                        typeChoisi = c.getTypeTransport();
                    } else if (c.getTypeTransport() != typeChoisi) {
                        return false;
                    }
                }
            }
            return true;
        } else {
            TypeTransport typeRequis = liaison.getTypeTransport();
            for (CarteTransport c : cartesPayees) {
                if (!c.estJoker() && c.getTypeTransport() != typeRequis) {
                    return false;
                }
            }
            return true;
        }
    }

    /**
     * Calcule la longueur du plus long chemin continu (en nombre de pions) possédé par ce joueur.
     * Règle officielle : les boucles et passages multiples par un même lieu sont autorisés,
     * mais chaque liaison ne peut être empruntée qu'une seule fois dans un même chemin.
     */
    public int calculerPlusLongChemin() {
        if (routesPossedees.isEmpty()) {
            return 0;
        }

        Set<Lieu> lieuxDepart = new HashSet<>();
        for (Liaison l : routesPossedees) {
            lieuxDepart.add(l.getLieu1());
            lieuxDepart.add(l.getLieu2());
        }

        int longueurMax = 0;
        boolean[] utilisees = new boolean[routesPossedees.size()];

        for (Lieu depart : lieuxDepart) {
            int longueur = dfsPlusLongChemin(depart, utilisees);
            if (longueur > longueurMax) {
                longueurMax = longueur;
            }
        }
        return longueurMax;
    }

    private int dfsPlusLongChemin(Lieu lieuActuel, boolean[] utilisees) {
        int maxDepuisIci = 0;
        for (int i = 0; i < routesPossedees.size(); i++) {
            if (!utilisees[i]) {
                Liaison liaison = routesPossedees.get(i);
                if (liaison.relie(lieuActuel)) {
                    utilisees[i] = true;
                    Lieu suivant = liaison.getAutreExtremite(lieuActuel);
                    int longueur = liaison.getLongueur() + dfsPlusLongChemin(suivant, utilisees);
                    if (longueur > maxDepuisIci) {
                        maxDepuisIci = longueur;
                    }
                    utilisees[i] = false;
                }
            }
        }
        return maxDepuisIci;
    }

    /**
     * Évalue tous les tickets du joueur et renvoie le nombre de tickets accomplis.
     */
    public int compterTicketsReussis() {
        int nbReussis = 0;
        for (CarteTicket t : this.tickets) {
            if (t.verifierAccomplissement(this.routesPossedees)) {
                nbReussis++;
            }
        }
        return nbReussis;
    }

    /**
     * Calcule le bilan net des tickets (+points pour chaque ticket accompli, -points sinon).
     */
    public int calculerScoreTickets() {
        int scoreTickets = 0;
        for (CarteTicket t : this.tickets) {
            if (t.verifierAccomplissement(this.routesPossedees)) {
                scoreTickets += t.getPoints();
            } else {
                scoreTickets -= t.getPoints();
            }
        }
        return scoreTickets;
    }

    /**
     * Calcule le score final hors bonus du chemin le plus long (qui dépend des autres joueurs).
     */
    public int calculerScoreFinal() {
        return this.score + calculerScoreTickets();
    }

    public String getPseudo() {
        return pseudo;
    }

    public String getCouleur() {
        return couleur;
    }

    public int getScore() {
        return score;
    }

    public int getNbPionsRestants() {
        return nbPionsRestants;
    }

    public int getMinTicketsAConserver() {
        return minTicketsAConserver;
    }

    public List<CarteTransport> getCartesEnMain() {
        return Collections.unmodifiableList(cartesEnMain);
    }

    public List<CarteTicket> getTickets() {
        return Collections.unmodifiableList(tickets);
    }

    public List<CarteTicket> getTicketsEnAttente() {
        return Collections.unmodifiableList(ticketsEnAttente);
    }

    public List<Liaison> getRoutesPossedees() {
        return Collections.unmodifiableList(routesPossedees);
    }

    @Override
    public String toString() {
        return "Joueur [" + pseudo + " (" + couleur + ") | Score routes=" + score + " | Pions=" + nbPionsRestants + "]";
    }
}
