package model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Classe centrale orchestrant le déroulement du jeu "Les Aventuriers du Rail - UTBM".
 * Entièrement découplée de l'affichage (aucun System.out.println) pour une intégration MVC propre.
 */
public class Partie {

    public static final int BONUS_CHEMIN_LE_PLUS_LONG = 10;
    public static final int NB_CARTES_INITIALES = 4;
    public static final int NB_TICKETS_INITIAUX = 4;
    public static final int MIN_TICKETS_INITIAUX = 2;
    public static final int MIN_TICKETS_EN_COURS = 1;

    private final int nbJoueurs;
    private int joueurActuelIndex;
    private boolean estDernierTour;
    private int nbToursRestants;

    private EtatPartie etatPartie;
    private EtatTour etatTour;

    private final Plateau plateau;
    private final List<Joueur> joueurs;
    private final PiocheCartes piocheCartes;
    private final DefausseCartes defausseCartes;
    private final PiocheTickets piocheTickets;
    private final List<CarteTicket> ticketsInitiauxRejetes = new ArrayList<>();
    private List<ResultatJoueur> resultatsFinaux = Collections.emptyList();

    /**
     * Constructeur standard initialisant automatiquement le plateau UTBM et les pioches.
     */
    public Partie(List<String> pseudosJoueurs, List<String> couleursJoueurs) {
        this(
                pseudosJoueurs,
                couleursJoueurs,
                InitialiseurReseau.creerPlateauUTBM(),
                null,
                null,
                null
        );
    }

    /**
     * Constructeur avec injection de dépendances (utile pour les tests unitaires ou cartes personnalisées).
     */
    public Partie(
            List<String> pseudosJoueurs,
            List<String> couleursJoueurs,
            Plateau plateau,
            DefausseCartes defausseCartes,
            PiocheCartes piocheCartes,
            PiocheTickets piocheTickets) {

        validerConfigurationJoueurs(pseudosJoueurs, couleursJoueurs);

        this.nbJoueurs = pseudosJoueurs.size();
        this.joueurActuelIndex = 0;
        this.estDernierTour = false;
        this.nbToursRestants = -1;
        this.etatPartie = EtatPartie.INITIALISATION;
        this.etatTour = EtatTour.ATTENTE_ACTION;

        this.plateau = (plateau != null) ? plateau : InitialiseurReseau.creerPlateauUTBM();
        this.defausseCartes = (defausseCartes != null) ? defausseCartes : new DefausseCartes();
        this.piocheCartes = (piocheCartes != null)
                ? piocheCartes
                : new PiocheCartes(this.defausseCartes, InitialiseurReseau.creerCartesTransport());
        this.piocheTickets = (piocheTickets != null)
                ? piocheTickets
                : new PiocheTickets(InitialiseurReseau.creerTicketsUTBM(this.plateau));

        this.joueurs = new ArrayList<>();
        for (int i = 0; i < nbJoueurs; i++) {
            this.joueurs.add(new Joueur(pseudosJoueurs.get(i), couleursJoueurs.get(i)));
        }
    }

    private void validerConfigurationJoueurs(List<String> pseudos, List<String> couleurs) {
        if (pseudos == null || pseudos.size() < 2 || pseudos.size() > 5) {
            throw new IllegalArgumentException("Une partie doit comporter entre 2 et 5 joueurs.");
        }
        if (couleurs == null || couleurs.size() != pseudos.size()) {
            throw new IllegalArgumentException("Chaque joueur doit disposer d'une couleur.");
        }

        Set<String> pseudosUniques = new HashSet<>();
        Set<String> couleursUniques = new HashSet<>();
        for (int i = 0; i < pseudos.size(); i++) {
            String p = pseudos.get(i);
            String c = couleurs.get(i);
            if (p == null || p.trim().isEmpty()) {
                throw new IllegalArgumentException("Les pseudos ne peuvent pas être vides.");
            }
            if (c == null || c.trim().isEmpty()) {
                throw new IllegalArgumentException("Les couleurs ne peuvent pas être vides.");
            }
            if (!pseudosUniques.add(p.trim().toLowerCase())) {
                throw new IllegalArgumentException("Chaque joueur doit avoir un pseudo unique : " + p);
            }
            if (!couleursUniques.add(c.trim().toLowerCase())) {
                throw new IllegalArgumentException("Chaque joueur doit avoir une couleur unique : " + c);
            }
        }
    }

    // ==========================================
    // INITIALISATION ET CHOIX DES TICKETS INITIAUX
    // ==========================================

    /**
     * Démarre la partie : mélange des pioches, révélation des 5 cartes visibles,
     * distribution de 4 cartes transport et de 4 tickets initiaux à chaque joueur.
     */
    public void demarrerPartie() {
        if (this.etatPartie != EtatPartie.INITIALISATION) {
            throw new IllegalStateException("La partie a déjà été démarrée.");
        }

        this.piocheCartes.melanger();
        this.piocheTickets.melanger();

        // Distribution initiale des 4 cartes transport par joueur
        for (Joueur joueur : this.joueurs) {
            for (int c = 0; c < NB_CARTES_INITIALES; c++) {
                CarteTransport carte = this.piocheCartes.piocherAveugle();
                if (carte != null) {
                    joueur.ajouterCarteEnMain(carte);
                }
            }
        }

        // Révélation des 5 premières cartes visibles + contrôle des 3 Jokers
        this.piocheCartes.ajouterVisibles();
        this.piocheCartes.verifierEtRenouvelerSiTroisJokers();

        // Distribution des 4 tickets initiaux (au moins 2 à conserver)
        this.ticketsInitiauxRejetes.clear();
        for (Joueur joueur : this.joueurs) {
            joueur.proposerTickets(this.piocheTickets.piocherTickets(NB_TICKETS_INITIAUX), MIN_TICKETS_INITIAUX);
        }

        this.etatPartie = EtatPartie.CHOIX_TICKETS_INITIAUX;
        this.etatTour = EtatTour.ATTENTE_ACTION;
    }

    /**
     * Enregistre le choix initial de tickets d'un joueur.
     * Dès que tous les joueurs ont validé, les tickets rejetés sont mélangés et remis sous la pioche.
     */
    public void validerTicketsInitiaux(Joueur joueur, List<CarteTicket> choisis) {
        if (this.etatPartie != EtatPartie.CHOIX_TICKETS_INITIAUX) {
            throw new IllegalStateException("La phase de choix initial des tickets n'est pas active.");
        }
        if (joueur == null || !this.joueurs.contains(joueur)) {
            throw new IllegalArgumentException("Ce joueur ne participe pas à cette partie.");
        }

        List<CarteTicket> rejetes = joueur.validerChoixTickets(choisis);
        this.ticketsInitiauxRejetes.addAll(rejetes);

        boolean tousOntValide = this.joueurs.stream().allMatch(j -> j.getTicketsEnAttente().isEmpty());
        if (tousOntValide) {
            Collections.shuffle(this.ticketsInitiauxRejetes);
            this.piocheTickets.remettreSousLaPioche(this.ticketsInitiauxRejetes);
            this.ticketsInitiauxRejetes.clear();
            this.etatPartie = EtatPartie.EN_COURS;
            this.etatTour = EtatTour.ATTENTE_ACTION;
        }
    }

    // ==========================================
    // ACTION 1 : PIOCHER DES CARTES TRANSPORT
    // ==========================================

    public boolean peutPiocherCarteVisible(int index) {
        if (this.etatPartie != EtatPartie.EN_COURS) {
            return false;
        }
        if (this.etatTour != EtatTour.ATTENTE_ACTION && this.etatTour != EtatTour.PIOCHE_DEUXIEME_CARTE) {
            return false;
        }
        List<CarteTransport> visibles = this.piocheCartes.getCartesVisibles();
        if (index < 0 || index >= visibles.size()) {
            return false;
        }
        if (this.etatTour == EtatTour.PIOCHE_DEUXIEME_CARTE && visibles.get(index).estJoker()) {
            return false;
        }
        return true;
    }

    public boolean peutPiocherAveugle() {
        if (this.etatPartie != EtatPartie.EN_COURS) {
            return false;
        }
        if (this.etatTour != EtatTour.ATTENTE_ACTION && this.etatTour != EtatTour.PIOCHE_DEUXIEME_CARTE) {
            return false;
        }
        return this.piocheCartes.peutPiocherAveugle();
    }

    public boolean piocherCarteVisible(int index) {
        if (!peutPiocherCarteVisible(index)) {
            return false;
        }

        boolean estJokerVisible = this.piocheCartes.getCartesVisibles().get(index).estJoker();
        CarteTransport carte = this.piocheCartes.piocherVisible(index);
        getJoueurActuel().ajouterCarteEnMain(carte);

        if (estJokerVisible) {
            // Un Joker face visible pris en 1re carte termine immédiatement le tour
            passerTourSuivant();
        } else {
            gererSuitePioche();
        }
        return true;
    }

    public boolean piocherCarteAveugle() {
        if (!peutPiocherAveugle()) {
            return false;
        }

        CarteTransport carte = this.piocheCartes.piocherAveugle();
        if (carte == null) {
            return false;
        }

        // Un Joker pioché à l'aveugle ne compte que pour 1 seule carte
        getJoueurActuel().ajouterCarteEnMain(carte);
        gererSuitePioche();
        return true;
    }

    private void gererSuitePioche() {
        if (this.etatTour == EtatTour.ATTENTE_ACTION && this.piocheCartes.peutPiocherDeuxiemeCarte()) {
            this.etatTour = EtatTour.PIOCHE_DEUXIEME_CARTE;
        } else {
            passerTourSuivant();
        }
    }

    // ==========================================
    // ACTION 2 : PRENDRE POSSESSION D'UNE LIAISON
    // ==========================================

    public boolean revendiquerRoute(Liaison liaison, List<CarteTransport> cartesPayees) {
        if (this.etatPartie != EtatPartie.EN_COURS || this.etatTour != EtatTour.ATTENTE_ACTION) {
            return false;
        }

        Joueur joueurActuel = getJoueurActuel();
        if (!this.plateau.estLiaisonRevendicable(liaison, joueurActuel, this.nbJoueurs)) {
            return false;
        }

        boolean succes = joueurActuel.poserPions(liaison, cartesPayees);
        if (succes) {
            this.defausseCartes.ajouterCartes(cartesPayees);
            passerTourSuivant();
            return true;
        }

        return false;
    }

    // ==========================================
    // ACTION 3 : PIOCHER DES TICKETS EN COURS DE PARTIE
    // ==========================================

    public boolean peutPiocherTickets() {
        return this.etatPartie == EtatPartie.EN_COURS
                && this.etatTour == EtatTour.ATTENTE_ACTION
                && !this.piocheTickets.estVide();
    }

    /**
     * Tire jusqu'à 3 tickets pour le joueur actif et passe le tour en état CHOIX_TICKET.
     * @return la liste non modifiable des tickets proposés au joueur (ou liste vide si action impossible).
     */
    public List<CarteTicket> piocherTickets() {
        if (!peutPiocherTickets()) {
            return Collections.emptyList();
        }

        List<CarteTicket> tires = this.piocheTickets.piocherTroisTickets();
        Joueur joueurActuel = getJoueurActuel();
        joueurActuel.proposerTickets(tires, MIN_TICKETS_EN_COURS);
        this.etatTour = EtatTour.CHOIX_TICKET;
        return joueurActuel.getTicketsEnAttente();
    }

    /**
     * Valide les tickets conservés par le joueur actif (au moins 1),
     * replace les rejetés sous la pioche et termine le tour.
     */
    public void validerTicketsEnCours(List<CarteTicket> choisis) {
        if (this.etatPartie != EtatPartie.EN_COURS || this.etatTour != EtatTour.CHOIX_TICKET) {
            throw new IllegalStateException("Aucune sélection de tickets n'est en cours.");
        }

        List<CarteTicket> rejetes = getJoueurActuel().validerChoixTickets(choisis);
        this.piocheTickets.remettreSousLaPioche(rejetes);
        passerTourSuivant();
    }

    // ==========================================
    // GESTION DES TOURS, FIN DE PARTIE ET SCORES
    // ==========================================

    /**
     * Clôture le tour du joueur courant, gère le déclenchement et le décompte du dernier tour,
     * puis passe au joueur suivant (ou termine la partie).
     */
    public void passerTourSuivant() {
        if (this.etatPartie != EtatPartie.EN_COURS) {
            return;
        }

        if (this.estDernierTour) {
            this.nbToursRestants--;
            if (this.nbToursRestants <= 0) {
                this.etatPartie = EtatPartie.TERMINEE;
                this.etatTour = EtatTour.PARTIE_TERMINEE;
                this.resultatsFinaux = calculerScoresFinaux();
                return;
            }
        } else if (getJoueurActuel().getNbPionsRestants() <= 2) {
            this.estDernierTour = true;
            // Chaque joueur, en incluant le déclencheur, joue exactement un dernier tour
            this.nbToursRestants = this.nbJoueurs;
        }

        this.joueurActuelIndex = (this.joueurActuelIndex + 1) % this.nbJoueurs;
        this.etatTour = EtatTour.ATTENTE_ACTION;
    }

    /**
     * Calcule le classement final complet selon les règles officielles :
     * - Points des liaisons + tickets accomplis - tickets non accomplis ;
     * - Bonus +10 pts pour le(s) joueur(s) détenant le plus long chemin continu ;
     * - Départage : score total, puis nombre de tickets réussis, puis détenteur du chemin le plus long.
     */
    public List<ResultatJoueur> calculerScoresFinaux() {
        int longueurMaxChemin = 0;
        int[] longueursChemins = new int[this.joueurs.size()];

        for (int i = 0; i < this.joueurs.size(); i++) {
            longueursChemins[i] = this.joueurs.get(i).calculerPlusLongChemin();
            if (longueursChemins[i] > longueurMaxChemin) {
                longueurMaxChemin = longueursChemins[i];
            }
        }

        List<ResultatJoueur> resultats = new ArrayList<>();
        for (int i = 0; i < this.joueurs.size(); i++) {
            Joueur joueur = this.joueurs.get(i);
            int scoreRoutes = joueur.getScore();
            int scoreTickets = joueur.calculerScoreTickets();
            int nbReussis = joueur.compterTicketsReussis();
            int nbEchoues = joueur.getTickets().size() - nbReussis;
            boolean aBonus = (longueurMaxChemin > 0 && longueursChemins[i] == longueurMaxChemin);
            int bonus = aBonus ? BONUS_CHEMIN_LE_PLUS_LONG : 0;

            resultats.add(new ResultatJoueur(
                    joueur,
                    scoreRoutes,
                    scoreTickets,
                    nbReussis,
                    nbEchoues,
                    longueursChemins[i],
                    aBonus,
                    bonus,
                    false
            ));
        }

        Collections.sort(resultats);

        if (!resultats.isEmpty()) {
            ResultatJoueur meilleur = resultats.get(0);
            for (int i = 0; i < resultats.size(); i++) {
                if (resultats.get(i).compareTo(meilleur) == 0) {
                    resultats.set(i, resultats.get(i).avecStatutVainqueur(true));
                }
            }
        }

        return Collections.unmodifiableList(resultats);
    }

    // ==========================================
    // GETTERS POUR LA VUE ET LE CONTRÔLEUR (MVC)
    // ==========================================

    public Joueur getJoueurActuel() {
        return this.joueurs.get(this.joueurActuelIndex);
    }

    public List<Joueur> getJoueurs() {
        return Collections.unmodifiableList(this.joueurs);
    }

    public int getNbJoueurs() {
        return this.nbJoueurs;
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

    public EtatPartie getEtatPartie() {
        return this.etatPartie;
    }

    public EtatTour getEtatTour() {
        return this.etatTour;
    }

    public boolean isEstDernierTour() {
        return this.estDernierTour;
    }

    public int getNbToursRestants() {
        return this.nbToursRestants;
    }

    public List<ResultatJoueur> getResultatsFinaux() {
        return this.resultatsFinaux;
    }
}
