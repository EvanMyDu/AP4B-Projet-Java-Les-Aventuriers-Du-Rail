package model;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Représente un participant de la partie.
 * Gère sa réserve de pions, son score en direct, sa main de cartes de transport, ses tickets secrets et ses liaisons conquises.
 */
public class Joueur {

    public static final int NB_PIONS_DEPART = 45;

    // ==========================================
    // ATTRIBUTS
    // ==========================================
    private final String pseudo;
    private final String couleur;
    private int score;
    private int nbPionsRestants;

    private final List<CarteTransport> cartesEnMain;
    private final List<CarteTicket> tickets;
    private final List<Liaison> routesPossedees;

    // ==========================================
    // CONSTRUCTEUR
    // ==========================================
    public Joueur(String pseudo, String couleur) {
        if (pseudo == null || pseudo.trim().isEmpty()) {
            throw new IllegalArgumentException("Le pseudo du joueur ne peut pas être vide.");
        }
        if (couleur == null || couleur.trim().isEmpty()) {
            throw new IllegalArgumentException("La couleur du joueur ne peut pas être vide.");
        }

        this.pseudo = pseudo;
        this.couleur = couleur;
        this.score = 0;
        this.nbPionsRestants = NB_PIONS_DEPART;

        this.cartesEnMain = new ArrayList<>();
        this.tickets = new ArrayList<>();
        this.routesPossedees = new ArrayList<>();
    }

    // ==========================================
    // ACTIONS DE JEU
    // ==========================================

    /**
     * Pioche une carte transport : soit l'une des 5 visibles (si indexVisible >= 0), soit à l'aveugle (si indexVisible == -1).
     */
    public void piocherCarteTransport(PiocheCartes pioche, int indexVisible) {
        if (pioche == null) {
            throw new IllegalArgumentException("La pioche de cartes ne peut pas être nulle.");
        }

        CarteTransport carte;
        if (indexVisible >= 0 && indexVisible < 5) {
            carte = pioche.piocherVisible(indexVisible);
        } else {
            carte = pioche.piocherAveugle();
        }

        if (carte != null) {
            this.cartesEnMain.add(carte);
        }
    }

    /**
     * Tire 3 nouveaux tickets depuis la pioche de tickets pour examen.
     */
    public List<CarteTicket> piocherTickets(PiocheTickets pioche) {
        if (pioche == null) {
            throw new IllegalArgumentException("La pioche de tickets ne peut pas être nulle.");
        }
        return pioche.piocherTroisTickets();
    }

    /**
     * Valide le choix des tickets conservés (au moins 1 en cours de jeu) et renvoie les cartes rejetées sous la pioche.
     * @param tires Les tickets initialement proposés au joueur.
     * @param choisis Les tickets que le joueur décide de conserver.
     * @param pioche La pioche de tickets pour réinsérer les cartes rejetées.
     */
    public void conserverTickets(List<CarteTicket> tires, List<CarteTicket> choisis, PiocheTickets pioche) {
        if (tires == null || choisis == null || pioche == null) {
            throw new IllegalArgumentException("Paramètres invalides pour la conservation des tickets.");
        }
        if (choisis.isEmpty()) {
            throw new IllegalArgumentException("Le joueur doit conserver au minimum 1 ticket.");
        }
        if (!tires.containsAll(choisis)) {
            throw new IllegalArgumentException("Les tickets choisis doivent faire partie des tickets tirés.");
        }

        // Ajout des tickets retenus
        this.tickets.addAll(choisis);

        // Remise sous la pioche des tickets non retenus
        List<CarteTicket> rejetes = new ArrayList<>(tires);
        rejetes.removeAll(choisis);
        pioche.remettreSousLaPioche(rejetes);
    }

    /**
     * Pose des pions sur une liaison pour en prendre possession selon les règles officielles :
     * 1. La liaison doit être libre.
     * 2. Le joueur doit disposer d'assez de pions restants.
     * 3. Le nombre de cartes fournies doit être égal à la longueur de la liaison.
     * 4. Les cartes doivent être de la couleur imposée par la liaison ou des Jokers.
     *
     * @param liaison La liaison convoitée.
     * @param cartesPayees La liste des cartes de sa main utilisées pour payer.
     * @return true si la route est prise avec succès, false sinon.
     */
    public boolean poserPions(Liaison liaison, List<CarteTransport> cartesPayees) {
        if (liaison == null || cartesPayees == null) {
            return false;
        }

        // Vérification de disponibilité
        if (liaison.estPrise()) {
            return false;
        }

        // Vérification du nombre de pions
        if (this.nbPionsRestants < liaison.getLongueur()) {
            return false;
        }

        // Vérification du coût en cartes
        if (cartesPayees.size() != liaison.getLongueur()) {
            return false;
        }

        // Vérification que le joueur possède bien ces cartes dans sa main
        if (!this.cartesEnMain.containsAll(cartesPayees)) {
            return false;
        }

        // Vérification de la compatibilité des cartes (couleur requise ou Jokers)
        TypeTransport typeRequis = liaison.getTypeTransport();
        for (CarteTransport c : cartesPayees) {
            if (!c.estJoker() && c.getTypeTransport() != typeRequis) {
                return false;
            }
        }

        // Déduction des cartes de la main
        for (CarteTransport c : cartesPayees) {
            this.cartesEnMain.remove(c);
        }

        // Déduction des pions
        this.nbPionsRestants -= liaison.getLongueur();

        // Attribution de la liaison
        liaison.attribuerA(this);
        this.routesPossedees.add(liaison);

        // Ajout immédiat des points de route au score
        this.score += liaison.getPointsAttribues();

        return true;
    }

    /**
     * Calcule le score final du joueur à la fin de la partie :
     * Score des liaisons + points des tickets accomplis - points des tickets inachevés.
     */
    public int calculerScoreFinal() {
        int scoreTotal = this.score;

        for (CarteTicket t : this.tickets) {
            if (t.verifierAccomplissement(this.routesPossedees)) {
                scoreTotal += t.getPoints();
            } else {
                scoreTotal -= t.getPoints();
            }
        }

        return scoreTotal;
    }

    public void ajouterScore(int points) {
        this.score += points;
    }

    public void retirerPions(int nb) {
        this.nbPionsRestants = Math.max(0, this.nbPionsRestants - nb);
    }

    // ==========================================
    // GETTERS
    // ==========================================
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

    public List<CarteTransport> getCartesEnMain() {
        return cartesEnMain;
    }

    public List<CarteTicket> getTickets() {
        return tickets;
    }

    public List<Liaison> getRoutesPossedees() {
        return Collections.unmodifiableList(routesPossedees);
    }

    @Override
    public String toString() {
        return "Joueur [" + pseudo + " (" + couleur + ") | Score=" + score + " | Pions=" + nbPionsRestants + "]";
    }
}
