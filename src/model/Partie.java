package model;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Classe centrale orchestrant le déroulement du jeu "Les Aventuriers du Rail - UTBM".
 * Elle gère l'état global de la partie, les joueurs, le plateau et les pioches.
 */
public class Partie {

    // ==========================================
    // ATTRIBUTS
    // ==========================================
    private final int nbJoueurs;
    private int joueurActuelIndex;
    private boolean estDernierTour;
    private int nbToursRestants; // Compte à rebours décrémenté lors du dernier tour

    // Entités en composition
    private final Plateau plateau;
    private final List<Joueur> joueurs;
    private final PiocheCartes piocheCartes;
    private final DefausseCartes defausseCartes;
    private final PiocheTickets piocheTickets;

    // ==========================================
    // CONSTRUCTEUR
    // ==========================================
    public Partie(List<String> pseudosJoueurs, List<String> couleursJoueurs) {
        if (pseudosJoueurs == null || pseudosJoueurs.size() < 2 || pseudosJoueurs.size() > 5) {
            throw new IllegalArgumentException("Une partie doit comporter entre 2 et 5 joueurs.");
        }
        if (couleursJoueurs == null || couleursJoueurs.size() != pseudosJoueurs.size()) {
            throw new IllegalArgumentException("Chaque joueur doit avoir une couleur unique.");
        }

        this.nbJoueurs = pseudosJoueurs.size();
        this.joueurActuelIndex = 0;
        this.estDernierTour = false;
        this.nbToursRestants = -1;

        // Instanciation du plateau et des pioches
        this.plateau = new Plateau(1920, 1080);
        this.defausseCartes = new DefausseCartes();
        this.piocheCartes = new PiocheCartes(this.defausseCartes);
        this.piocheTickets = new PiocheTickets();

        // Création des joueurs
        this.joueurs = new ArrayList<>();
        for (int i = 0; i < nbJoueurs; i++) {
            this.joueurs.add(new Joueur(pseudosJoueurs.get(i), couleursJoueurs.get(i)));
        }
    }

    // ==========================================
    // CYCLE DE VIE ET DÉROULEMENT DU JEU
    // ==========================================

    /**
     * Démarre la partie : mélange des pioches, distribution de 4 cartes wagon à chaque joueur,
     * et révélation des 5 premières cartes visibles.
     */
    public void demarrerPartie() {
        System.out.println("=== Démarrage de la partie sur le réseau UTBM ===");

        // 1. Mélange des pioches
        this.piocheCartes.melanger();
        this.piocheTickets.melanger();

        // 2. Révélation des 5 cartes transport visibles
        for (int i = 0; i < 5; i++) {
            this.piocheCartes.remplacerVisible(i);
        }
        this.piocheCartes.verifierEtRenouvelerSiTroisJokers();

        // 3. Distribution initiale des cartes transport (4 par joueur)
        for (Joueur joueur : this.joueurs) {
            for (int c = 0; c < 4; c++) {
                CarteTransport carte = this.piocheCartes.piocherAveugle();
                if (carte != null) {
                    joueur.getCartesEnMain().add(carte);
                }
            }
        }

        System.out.println("Partie initialisée avec " + this.nbJoueurs + " joueurs.");
    }

    /**
     * Action orchestrée : le joueur actif tente de prendre possession d'une liaison.
     * Si la validation réussit, les cartes payées vont à la défausse et la fin de partie est vérifiée.
     */
    public boolean revendiquerRoute(Liaison liaison, List<CarteTransport> cartesPayees) {
        Joueur joueurActuel = getJoueurActuel();

        // Vérification des règles de topologie (voies simples / doubles à 2-3 joueurs)
        if (!this.plateau.estLiaisonRevendicable(liaison, joueurActuel, this.nbJoueurs)) {
            return false;
        }

        // Exécution de l'action par le joueur
        boolean succes = joueurActuel.poserPions(liaison, cartesPayees);
        if (succes) {
            // Envoi des cartes jouées à la défausse
            this.defausseCartes.ajouterCartes(cartesPayees);

            // Vérification du déclenchement du dernier tour
            verifierFinPartie();
            return true;
        }

        return false;
    }

    /**
     * Passe au joueur suivant, ou siffle la fin de partie si le compte à rebours est épuisé.
     */
    public void passerTourSuivant() {
        if (this.estDernierTour) {
            this.nbToursRestants--;
            if (this.nbToursRestants == 0) {
                System.out.println("Fin définitive de la partie !");
                calculerScoresFinaux();
                return;
            }
        }

        this.joueurActuelIndex = (this.joueurActuelIndex + 1) % this.nbJoueurs;
        System.out.println("C'est au tour de : " + getJoueurActuel().getPseudo());
    }

    /**
     * Vérifie si les conditions de fin de partie sont remplies (réserve <= 2 pions).
     * @return true si le dernier tour est activé.
     */
    public boolean verifierFinPartie() {
        Joueur joueurCourant = getJoueurActuel();

        if (!this.estDernierTour && joueurCourant.getNbPionsRestants() <= 2) {
            this.estDernierTour = true;
            this.nbToursRestants = this.nbJoueurs; // Chaque joueur joue exactement un dernier tour
            System.out.println("ATTENTION : " + joueurCourant.getPseudo() 
                + " n'a plus que " + joueurCourant.getNbPionsRestants() 
                + " pions ! Dernier tour enclenché !");
            return true;
        }

        return this.estDernierTour;
    }

    /**
     * Effectue le décompte complet des points à la fin du jeu.
     */
    public void calculerScoresFinaux() {
        System.out.println("\n========== CLASSEMENT FINAL ==========");

        Joueur vainqueur = null;
        int maxScore = Integer.MIN_VALUE;

        for (Joueur joueur : this.joueurs) {
            int scoreFinal = joueur.calculerScoreFinal();
            System.out.println(joueur.getPseudo() + " (" + joueur.getCouleur() + ") : " + scoreFinal + " points");

            if (scoreFinal > maxScore) {
                maxScore = scoreFinal;
                vainqueur = joueur;
            }
        }

        if (vainqueur != null) {
            System.out.println("\n Victoire de " + vainqueur.getPseudo() + " ! ");
        }
    }

    // ==========================================
    // GETTERS & ACCESSEURS
    // ==========================================
    public Joueur getJoueurActuel() {
        return this.joueurs.get(this.joueurActuelIndex);
    }

    public List<Joueur> getJoueurs() {
        return Collections.unmodifiableList(this.joueurs);
    }

    public Plateau getPlateau() {
        return this.plateau;
    }

    public PiocheCartes getPiocheCartes() {
        return this.piocheCartes;
    }

    public DefausseCartes getDefausseCartes() {
        return this.defausseCartes;
    }

    public PiocheTickets getPiocheTickets() {
        return this.piocheTickets;
    }

    public boolean isEstDernierTour() {
        return this.estDernierTour;
    }

    public int getNbToursRestants() {
        return this.nbToursRestants;
    }
}
