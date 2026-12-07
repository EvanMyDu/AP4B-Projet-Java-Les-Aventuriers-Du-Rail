package model;

/**
 * Objet immuable contenant le détail complet du décompte final d'un joueur.
 * Permet à la Vue (console ou GUI) d'afficher le classement sans accès console dans le Modèle.
 */
public class ResultatJoueur implements Comparable<ResultatJoueur> {

    private final Joueur joueur;
    private final int scoreRoutes;
    private final int scoreTickets;
    private final int nbTicketsReussis;
    private final int nbTicketsEchoues;
    private final int longueurPlusLongChemin;
    private final boolean aBonusCheminLePlusLong;
    private final int bonusCheminLePlusLong;
    private final int scoreTotal;
    private final boolean estVainqueur;

    public ResultatJoueur(
            Joueur joueur,
            int scoreRoutes,
            int scoreTickets,
            int nbTicketsReussis,
            int nbTicketsEchoues,
            int longueurPlusLongChemin,
            boolean aBonusCheminLePlusLong,
            int bonusCheminLePlusLong,
            boolean estVainqueur) {
        this.joueur = joueur;
        this.scoreRoutes = scoreRoutes;
        this.scoreTickets = scoreTickets;
        this.nbTicketsReussis = nbTicketsReussis;
        this.nbTicketsEchoues = nbTicketsEchoues;
        this.longueurPlusLongChemin = longueurPlusLongChemin;
        this.aBonusCheminLePlusLong = aBonusCheminLePlusLong;
        this.bonusCheminLePlusLong = bonusCheminLePlusLong;
        this.scoreTotal = scoreRoutes + scoreTickets + bonusCheminLePlusLong;
        this.estVainqueur = estVainqueur;
    }

    public ResultatJoueur avecStatutVainqueur(boolean vainqueur) {
        return new ResultatJoueur(
                joueur,
                scoreRoutes,
                scoreTickets,
                nbTicketsReussis,
                nbTicketsEchoues,
                longueurPlusLongChemin,
                aBonusCheminLePlusLong,
                bonusCheminLePlusLong,
                vainqueur
        );
    }

    /**
     * Départage officiel des Aventuriers du Rail (ordre décroissant) :
     * 1. Score total le plus élevé ;
     * 2. Plus grand nombre de tickets réussis ;
     * 3. Détention de la carte bonus "Chemin le plus long".
     */
    @Override
    public int compareTo(ResultatJoueur autre) {
        int cmpScore = Integer.compare(autre.scoreTotal, this.scoreTotal);
        if (cmpScore != 0) {
            return cmpScore;
        }
        int cmpTickets = Integer.compare(autre.nbTicketsReussis, this.nbTicketsReussis);
        if (cmpTickets != 0) {
            return cmpTickets;
        }
        return Boolean.compare(autre.aBonusCheminLePlusLong, this.aBonusCheminLePlusLong);
    }

    public Joueur getJoueur() {
        return joueur;
    }

    public int getScoreRoutes() {
        return scoreRoutes;
    }

    public int getScoreTickets() {
        return scoreTickets;
    }

    public int getNbTicketsReussis() {
        return nbTicketsReussis;
    }

    public int getNbTicketsEchoues() {
        return nbTicketsEchoues;
    }

    public int getLongueurPlusLongChemin() {
        return longueurPlusLongChemin;
    }

    public boolean aBonusCheminLePlusLong() {
        return aBonusCheminLePlusLong;
    }

    public int getBonusCheminLePlusLong() {
        return bonusCheminLePlusLong;
    }

    public int getScoreTotal() {
        return scoreTotal;
    }

    public boolean isEstVainqueur() {
        return estVainqueur;
    }

    @Override
    public String toString() {
        return (estVainqueur ? "[VAINQUEUR] " : "")
                + joueur.getPseudo() + " (" + joueur.getCouleur() + ") : " + scoreTotal + " pts"
                + " [Routes=" + scoreRoutes
                + ", Tickets=" + scoreTickets + " (" + nbTicketsReussis + " réussis / " + nbTicketsEchoues + " échoués)"
                + ", Plus long chemin=" + longueurPlusLongChemin
                + (aBonusCheminLePlusLong ? " (+" + bonusCheminLePlusLong + " pts)" : "")
                + "]";
    }
}
