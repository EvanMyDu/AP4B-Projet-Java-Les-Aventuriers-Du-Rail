package model;

import java.util.ArrayList;
import java.util.List;

/**
 * Classe utilitaire chargée de construire les données initiales du jeu
 * "Les Aventuriers du Rail - UTBM" (plateau, cartes transport et tickets).
 */
public final class InitialiseurReseau {

    private static final int NB_CARTES_PAR_TYPE = 12;
    private static final int NB_CARTES_JOKER = 14;

    private InitialiseurReseau() {
    }

    /**
     * Crée le plateau UTBM avec ses lieux (coordonnées normalisées dans [0.0, 1.0]),
     * ses liaisons colorées, ses liaisons neutres (grises) et ses voies doubles.
     */
    public static Plateau creerPlateauUTBM() {
        Plateau plateau = new Plateau();

        // Campus BELFORT (nord)
        Lieu gareBelfort = new Lieu("Gare de Belfort", Campus.BELFORT, 0.15, 0.15);
        Lieu batimentA = new Lieu("Bâtiment A", Campus.BELFORT, 0.35, 0.10);
        Lieu ruBelfort = new Lieu("RU Belfort", Campus.BELFORT, 0.55, 0.18);
        Lieu bibliotheque = new Lieu("Bibliothèque Belfort", Campus.BELFORT, 0.78, 0.14);
        Lieu foyerBelfort = new Lieu("Foyer Belfort", Campus.BELFORT, 0.25, 0.32);

        // Campus SEVENANS (centre)
        Lieu titan = new Lieu("Plateforme Titan", Campus.SEVENANS, 0.45, 0.46);
        Lieu amphis = new Lieu("Amphithéâtres Sevenans", Campus.SEVENANS, 0.68, 0.42);
        Lieu crousSevenans = new Lieu("CROUS Sevenans", Campus.SEVENANS, 0.22, 0.55);
        Lieu halleSports = new Lieu("Halle des Sports", Campus.SEVENANS, 0.85, 0.54);
        Lieu gareTGV = new Lieu("Gare TGV Meroux", Campus.SEVENANS, 0.52, 0.62);

        // Campus MONTBELIARD (sud)
        Lieu chateauMontbe = new Lieu("Château de Montbéliard", Campus.MONTBELIARD, 0.18, 0.84);
        Lieu numerica = new Lieu("Numerica", Campus.MONTBELIARD, 0.44, 0.82);
        Lieu batimentP = new Lieu("Bâtiment P", Campus.MONTBELIARD, 0.68, 0.86);
        Lieu ruMontbe = new Lieu("RU Montbéliard", Campus.MONTBELIARD, 0.88, 0.78);

        // Liaisons intra-Belfort
        plateau.ajouterLiaison(new Liaison(gareBelfort, batimentA, 2, TypeTransport.BUS));
        plateau.ajouterLiaison(new Liaison(gareBelfort, foyerBelfort, 2, TypeTransport.MARCHE));
        plateau.ajouterLiaison(new Liaison(batimentA, ruBelfort, 2, TypeTransport.MARCHE));
        plateau.ajouterLiaison(new Liaison(batimentA, foyerBelfort, 1, TypeTransport.NEUTRE));
        plateau.ajouterLiaison(new Liaison(ruBelfort, bibliotheque, 3, TypeTransport.VELO));
        plateau.ajouterLiaison(new Liaison(ruBelfort, amphis, 3, TypeTransport.TRAIN));

        // Voies doubles Belfort <-> Sevenans
        plateau.ajouterLiaison(new Liaison(foyerBelfort, titan, 3, TypeTransport.VOITURE));
        plateau.ajouterLiaison(new Liaison(foyerBelfort, titan, 3, TypeTransport.BUS));
        plateau.ajouterLiaison(new Liaison(foyerBelfort, crousSevenans, 3, TypeTransport.VELO));

        // Liaisons intra-Sevenans
        plateau.ajouterLiaison(new Liaison(crousSevenans, titan, 2, TypeTransport.MARCHE));
        plateau.ajouterLiaison(new Liaison(titan, amphis, 2, TypeTransport.NEUTRE));
        plateau.ajouterLiaison(new Liaison(amphis, halleSports, 2, TypeTransport.VELO));
        plateau.ajouterLiaison(new Liaison(bibliotheque, halleSports, 4, TypeTransport.TRAIN));
        plateau.ajouterLiaison(new Liaison(titan, gareTGV, 2, TypeTransport.VOITURE));
        plateau.ajouterLiaison(new Liaison(amphis, gareTGV, 2, TypeTransport.BUS));
        plateau.ajouterLiaison(new Liaison(halleSports, gareTGV, 3, TypeTransport.NEUTRE));

        // Voies doubles et simples Sevenans <-> Montbéliard
        plateau.ajouterLiaison(new Liaison(crousSevenans, chateauMontbe, 4, TypeTransport.BUS));
        plateau.ajouterLiaison(new Liaison(gareTGV, numerica, 3, TypeTransport.VOITURE));
        plateau.ajouterLiaison(new Liaison(gareTGV, numerica, 3, TypeTransport.TRAIN));
        plateau.ajouterLiaison(new Liaison(gareTGV, batimentP, 4, TypeTransport.VELO));
        plateau.ajouterLiaison(new Liaison(halleSports, ruMontbe, 3, TypeTransport.BUS));

        // Liaisons intra-Montbéliard
        plateau.ajouterLiaison(new Liaison(chateauMontbe, numerica, 3, TypeTransport.MARCHE));
        plateau.ajouterLiaison(new Liaison(numerica, batimentP, 2, TypeTransport.NEUTRE));
        plateau.ajouterLiaison(new Liaison(batimentP, ruMontbe, 2, TypeTransport.VELO));
        plateau.ajouterLiaison(new Liaison(chateauMontbe, batimentP, 5, TypeTransport.TRAIN));

        return plateau;
    }

    /**
     * Crée le paquet complet de cartes transport (12 par type standard + 14 Jokers = 74 cartes).
     */
    public static List<CarteTransport> creerCartesTransport() {
        List<CarteTransport> cartes = new ArrayList<>();
        TypeTransport[] typesStandards = {
                TypeTransport.BUS,
                TypeTransport.VELO,
                TypeTransport.TRAIN,
                TypeTransport.VOITURE,
                TypeTransport.MARCHE
        };

        for (TypeTransport type : typesStandards) {
            for (int i = 0; i < NB_CARTES_PAR_TYPE; i++) {
                cartes.add(new CarteTransport(type));
            }
        }
        for (int i = 0; i < NB_CARTES_JOKER; i++) {
            cartes.add(new CarteTransport(TypeTransport.JOKER));
        }
        return cartes;
    }

    /**
     * Crée le paquet de 26 tickets d'objectif sur le plateau UTBM
     * (suffisant pour 5 joueurs : 20 tickets initiaux + pioches en cours de partie).
     */
    public static List<CarteTicket> creerTicketsUTBM(Plateau plateau) {
        List<CarteTicket> tickets = new ArrayList<>();

        ajouterTicket(tickets, plateau, 12, "Gare de Belfort", "RU Montbéliard");
        ajouterTicket(tickets, plateau, 11, "Bibliothèque Belfort", "Château de Montbéliard");
        ajouterTicket(tickets, plateau, 10, "Bâtiment A", "Bâtiment P");
        ajouterTicket(tickets, plateau, 9, "Gare de Belfort", "Château de Montbéliard");
        ajouterTicket(tickets, plateau, 9, "RU Belfort", "Château de Montbéliard");
        ajouterTicket(tickets, plateau, 9, "Bibliothèque Belfort", "Numerica");
        ajouterTicket(tickets, plateau, 8, "Bâtiment A", "RU Montbéliard");
        ajouterTicket(tickets, plateau, 8, "Foyer Belfort", "Bâtiment P");
        ajouterTicket(tickets, plateau, 8, "Gare de Belfort", "Numerica");
        ajouterTicket(tickets, plateau, 7, "RU Belfort", "Numerica");
        ajouterTicket(tickets, plateau, 7, "CROUS Sevenans", "RU Montbéliard");
        ajouterTicket(tickets, plateau, 7, "Gare de Belfort", "Halle des Sports");
        ajouterTicket(tickets, plateau, 7, "Foyer Belfort", "RU Montbéliard");
        ajouterTicket(tickets, plateau, 6, "Bibliothèque Belfort", "Gare TGV Meroux");
        ajouterTicket(tickets, plateau, 6, "Bâtiment A", "Halle des Sports");
        ajouterTicket(tickets, plateau, 6, "Plateforme Titan", "RU Montbéliard");
        ajouterTicket(tickets, plateau, 6, "Plateforme Titan", "Château de Montbéliard");
        ajouterTicket(tickets, plateau, 6, "Amphithéâtres Sevenans", "Château de Montbéliard");
        ajouterTicket(tickets, plateau, 5, "Gare de Belfort", "Plateforme Titan");
        ajouterTicket(tickets, plateau, 5, "Foyer Belfort", "Gare TGV Meroux");
        ajouterTicket(tickets, plateau, 5, "RU Belfort", "CROUS Sevenans");
        ajouterTicket(tickets, plateau, 5, "CROUS Sevenans", "Bâtiment P");
        ajouterTicket(tickets, plateau, 5, "Halle des Sports", "Numerica");
        ajouterTicket(tickets, plateau, 4, "Bâtiment A", "Amphithéâtres Sevenans");
        ajouterTicket(tickets, plateau, 4, "Plateforme Titan", "Numerica");
        ajouterTicket(tickets, plateau, 4, "Amphithéâtres Sevenans", "Bâtiment P");

        return tickets;
    }

    private static void ajouterTicket(List<CarteTicket> tickets, Plateau plateau, int points, String nomDepart, String nomArrivee) {
        Lieu depart = plateau.getLieuParNom(nomDepart);
        Lieu arrivee = plateau.getLieuParNom(nomArrivee);
        if (depart == null || arrivee == null) {
            throw new IllegalStateException("Lieu introuvable lors de la création du ticket : " + nomDepart + " -> " + nomArrivee);
        }
        tickets.add(new CarteTicket(points, depart, arrivee));
    }
}
