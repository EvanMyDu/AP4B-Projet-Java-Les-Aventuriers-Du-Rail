import model.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;


/**
 * Programme de validation console du cœur logique (Modèle) avant branchement MVC.
 */
public class MainV2 {

    public static void main(String[] args) {
        System.out.println("=== Validation complète du Modèle : Les Aventuriers du Rail - UTBM ===");

        testerPartieCompleteUTBM();
        testerReglesPiocheEtJokers();
        testerRoutesGrisesDoublonsEtVoiesDoubles();
        testerDernierTourEtCheminLePlusLong();

        System.out.println("=== TOUS LES TESTS DU MODÈLE SONT PASSÉS AVEC SUCCÈS ===");

    }

    private static void verifier(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError("ÉCHEC DU TEST : " + message);
        }
        System.out.println("[OK] " + message);
    }

    private static void testerPartieCompleteUTBM() {
        System.out.println("--- 1. Test d'initialisation UTBM et phase de tickets ---");
        Partie partie = new Partie(
                Arrays.asList("Alice", "Bob", "Charlie"),
                Arrays.asList("Rouge", "Bleu", "Vert")
        );

        verifier(partie.getEtatPartie() == EtatPartie.INITIALISATION, "État initial = INITIALISATION");
        partie.demarrerPartie();
        verifier(partie.getEtatPartie() == EtatPartie.CHOIX_TICKETS_INITIAUX, "Passage en CHOIX_TICKETS_INITIAUX");
        verifier(partie.getPiocheCartes().getCartesVisibles().size() == 5, "5 cartes transport visibles révélées");

        for (Joueur j : partie.getJoueurs()) {
            verifier(j.getCartesEnMain().size() == 4, j.getPseudo() + " reçoit 4 cartes transport");
            verifier(j.getTicketsEnAttente().size() == 4, j.getPseudo() + " reçoit 4 tickets initiaux");
        }

        // Action bloquée tant que tout le monde n'a pas choisi ses tickets initiaux
        verifier(!partie.piocherCarteAveugle(), "Pioche bloquée pendant CHOIX_TICKETS_INITIAUX");

        // Chaque joueur garde 2 tickets sur 4
        for (Joueur j : partie.getJoueurs()) {
            List<CarteTicket> choisis = new ArrayList<>(j.getTicketsEnAttente().subList(0, 2));
            partie.validerTicketsInitiaux(j, choisis);
        }
        verifier(partie.getEtatPartie() == EtatPartie.EN_COURS, "Tous ont validé -> partie EN_COURS");

        // Test Action 3 : piocher des tickets en cours de partie
        Joueur alice = partie.getJoueurActuel();
        List<CarteTicket> tires = partie.piocherTickets();
        verifier(tires.size() == 3 && partie.getEtatTour() == EtatTour.CHOIX_TICKET, "Alice tire 3 tickets -> CHOIX_TICKET");
        partie.validerTicketsEnCours(Collections.singletonList(tires.get(0)));
        verifier(alice.getTickets().size() == 3, "Alice possède maintenant 3 tickets");
        verifier(partie.getJoueurActuel().getPseudo().equals("Bob") && partie.getEtatTour() == EtatTour.ATTENTE_ACTION,
                "Le tour passe à Bob en ATTENTE_ACTION");
    }

    private static void testerReglesPiocheEtJokers() {
        System.out.println("--- 2. Test des règles de pioche et des Jokers ---");
        Plateau plateau = new Plateau();
        Lieu a = new Lieu("A", Campus.BELFORT, 0.1, 0.1);
        Lieu b = new Lieu("B", Campus.SEVENANS, 0.5, 0.5);
        Lieu c = new Lieu("C", Campus.MONTBELIARD, 0.9, 0.9);
        plateau.ajouterLiaison(new Liaison(a, b, 2, TypeTransport.BUS));
        plateau.ajouterLiaison(new Liaison(b, c, 2, TypeTransport.VELO));

        DefausseCartes defausse = new DefausseCartes();
        List<CarteTransport> cartes = new ArrayList<>();
        // 8 cartes initiales pour 2 joueurs
        for (int i = 0; i < 8; i++) {
            cartes.add(new CarteTransport(TypeTransport.BUS));
        }
        // 5 visibles contrôlées (0=BUS, 1=JOKER, 2=VELO, 3=TRAM, 4=MARCHE) + pioche (JOKER puis NAVETTE puis BUS)
        cartes.add(new CarteTransport(TypeTransport.BUS));
        cartes.add(new CarteTransport(TypeTransport.JOKER));
        cartes.add(new CarteTransport(TypeTransport.VELO));
        cartes.add(new CarteTransport(TypeTransport.TRAM));
        cartes.add(new CarteTransport(TypeTransport.MARCHE));
        cartes.add(new CarteTransport(TypeTransport.JOKER));
        cartes.add(new CarteTransport(TypeTransport.NAVETTE));
        cartes.add(new CarteTransport(TypeTransport.BUS));

        List<CarteTicket> tickets = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            tickets.add(new CarteTicket(5, a, c));
        }

        PiocheCartes piocheCartes = new PiocheCartes(defausse, cartes);
        PiocheTickets piocheTickets = new PiocheTickets(tickets);
        Partie partie = new Partie(
                Arrays.asList("J1", "J2"),
                Arrays.asList("Jaune", "Noir"),
                plateau, defausse, piocheCartes, piocheTickets
        );

        // Démarrage sans mélange aléatoire : on valide avec demarrerPartie() puis on inspecte les cartes visibles
        partie.demarrerPartie();
        for (Joueur j : partie.getJoueurs()) {
            partie.validerTicketsInitiaux(j, new ArrayList<>(j.getTicketsEnAttente().subList(0, 2)));
        }

        // Trouver un index normal et un index Joker parmi les visibles
        int idxNormal = -1;
        int idxJoker = -1;
        List<CarteTransport> visibles = partie.getPiocheCartes().getCartesVisibles();
        for (int i = 0; i < visibles.size(); i++) {
            if (visibles.get(i).estJoker() && idxJoker == -1) {
                idxJoker = i;
            } else if (!visibles.get(i).estJoker() && idxNormal == -1) {
                idxNormal = i;
            }
        }

        // Cas 1 : 1re carte normale -> PIOCHE_DEUXIEME_CARTE
        Joueur j1 = partie.getJoueurActuel();
        verifier(partie.piocherCarteVisible(idxNormal), "J1 pioche 1re carte visible normale");
        verifier(partie.getJoueurActuel() == j1 && partie.getEtatTour() == EtatTour.PIOCHE_DEUXIEME_CARTE,
                "J1 reste actif en PIOCHE_DEUXIEME_CARTE");

        // Cas 2 : Joker visible interdit en 2e carte
        visibles = partie.getPiocheCartes().getCartesVisibles();
        idxJoker = -1;
        for (int i = 0; i < visibles.size(); i++) {
            if (visibles.get(i).estJoker()) {
                idxJoker = i;
                break;
            }
        }
        if (idxJoker != -1) {
            verifier(!partie.peutPiocherCarteVisible(idxJoker), "Joker visible interdit en 2e carte");
            verifier(!partie.piocherCarteVisible(idxJoker), "Refus effectif du Joker visible en 2e carte");
        }

        // Cas 3 : 2e carte à l'aveugle -> fin du tour
        verifier(partie.piocherCarteAveugle(), "J1 pioche sa 2e carte à l'aveugle");
        verifier(partie.getJoueurActuel() != j1 && partie.getEtatTour() == EtatTour.ATTENTE_ACTION,
                "Le tour passe à J2 en ATTENTE_ACTION");

        // Cas 4 : Joker visible en 1re carte termine immédiatement le tour
        visibles = partie.getPiocheCartes().getCartesVisibles();
        idxJoker = -1;
        for (int i = 0; i < visibles.size(); i++) {
            if (visibles.get(i).estJoker()) {
                idxJoker = i;
                break;
            }
        }
        if (idxJoker != -1) {
            Joueur j2 = partie.getJoueurActuel();
            verifier(partie.piocherCarteVisible(idxJoker), "J2 prend un Joker visible en 1re carte");
            verifier(partie.getJoueurActuel() != j2 && partie.getEtatTour() == EtatTour.ATTENTE_ACTION,
                    "Le Joker visible termine immédiatement le tour de J2");
        }
    }

    private static void testerRoutesGrisesDoublonsEtVoiesDoubles() {
        System.out.println("--- 3. Test routes grises (NEUTRE), anti-doublons et voies doubles à 2 joueurs ---");
        Plateau plateau = new Plateau();
        Lieu a = new Lieu("A", Campus.BELFORT, 0.1, 0.1);
        Lieu b = new Lieu("B", Campus.SEVENANS, 0.5, 0.5);
        Lieu c = new Lieu("C", Campus.MONTBELIARD, 0.9, 0.9);
        Liaison routeGrise = new Liaison(a, b, 2, TypeTransport.NEUTRE);
        Liaison voieDouble1 = new Liaison(b, c, 2, TypeTransport.BUS);
        Liaison voieDouble2 = new Liaison(b, c, 2, TypeTransport.VELO);
        plateau.ajouterLiaison(routeGrise);
        plateau.ajouterLiaison(voieDouble1);
        plateau.ajouterLiaison(voieDouble2);

        DefausseCartes defausse = new DefausseCartes();
        List<CarteTransport> cartes = new ArrayList<>();
        for (int i = 0; i < 20; i++) {
            cartes.add(new CarteTransport(TypeTransport.BUS));
        }
        List<CarteTicket> tickets = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            tickets.add(new CarteTicket(6, a, c));
        }

        Partie partie = new Partie(
                Arrays.asList("Alice", "Bob"),
                Arrays.asList("Rouge", "Bleu"),
                plateau, defausse, new PiocheCartes(defausse, cartes), new PiocheTickets(tickets)
        );
        partie.demarrerPartie();
        for (Joueur j : partie.getJoueurs()) {
            partie.validerTicketsInitiaux(j, new ArrayList<>(j.getTicketsEnAttente().subList(0, 2)));
        }

        Joueur alice = partie.getJoueurActuel();
        CarteTransport premiereCarte = alice.getCartesEnMain().get(0);

        // Tentative de triche avec deux fois la même instance de carte
        verifier(!partie.revendiquerRoute(routeGrise, Arrays.asList(premiereCarte, premiereCarte)),
                "Rejet du paiement avec doublon de la même carte");

        // Paiement valide d'une route grise (NEUTRE) avec 2 cartes BUS identiques
        List<CarteTransport> paiementValide = Arrays.asList(
                alice.getCartesEnMain().get(0),
                alice.getCartesEnMain().get(1)
        );
        verifier(partie.revendiquerRoute(routeGrise, paiementValide), "Alice prend la route grise avec 2 BUS");
        verifier(routeGrise.estPrise() && routeGrise.getProprietaire() == alice, "Route grise attribuée à Alice");
        verifier(partie.getDefausseCartes().getNbCartes() == 2, "Les 2 cartes payées sont dans la défausse");

        // Bob prend voieDouble1 -> voieDouble2 doit devenir bloquée à 2 joueurs
        Joueur bob = partie.getJoueurActuel();
        List<CarteTransport> paiementBob = Arrays.asList(
                bob.getCartesEnMain().get(0),
                bob.getCartesEnMain().get(1)
        );
        verifier(partie.revendiquerRoute(voieDouble1, paiementBob), "Bob prend la 1re voie double");
        verifier(!plateau.estLiaisonRevendicable(voieDouble2, alice, 2),
                "La 2e voie parallèle est bloquée à 2 joueurs");
    }

    private static void testerDernierTourEtCheminLePlusLong() {
        System.out.println("--- 4. Test du dernier tour (<= 2 pions), chemin le plus long et classement ---");
        Plateau plateau = new Plateau();
        Lieu[] lieux = new Lieu[10];
        for (int i = 0; i < 10; i++) {
            lieux[i] = new Lieu("L" + i, Campus.SEVENANS, 0.1 * i, 0.5);
        }
        List<Liaison> liaisons = new ArrayList<>();
        // 8 liaisons de longueur 6 (6 * 7 = 42, + 1 de longueur 1 = 43 -> reste 2 pions !)
        for (int i = 0; i < 7; i++) {
            Liaison l = new Liaison(lieux[i], lieux[i + 1], 6, TypeTransport.BUS);
            plateau.ajouterLiaison(l);
            liaisons.add(l);
        }
        Liaison declencheur = new Liaison(lieux[7], lieux[8], 1, TypeTransport.BUS);
        Liaison finale = new Liaison(lieux[8], lieux[9], 2, TypeTransport.BUS);
        plateau.ajouterLiaison(declencheur);
        plateau.ajouterLiaison(finale);

        DefausseCartes defausse = new DefausseCartes();
        List<CarteTransport> cartes = new ArrayList<>();
        for (int i = 0; i < 120; i++) {
            cartes.add(new CarteTransport(TypeTransport.BUS));
        }
        List<CarteTicket> tickets = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            tickets.add(new CarteTicket(10, lieux[0], lieux[7]));
        }

        Partie partie = new Partie(
                Arrays.asList("Alice", "Bob"),
                Arrays.asList("Rouge", "Bleu"),
                plateau, defausse, new PiocheCartes(defausse, cartes), new PiocheTickets(tickets)
        );
        partie.demarrerPartie();
        for (Joueur j : partie.getJoueurs()) {
            partie.validerTicketsInitiaux(j, new ArrayList<>(j.getTicketsEnAttente().subList(0, 2)));
        }

        // Alice accumule assez de cartes et prend 7 liaisons de 6 + 1 liaison de 1 = 43 pions utilisés (reste 2)
        Joueur alice = partie.getJoueurs().get(0);
        for (int i = 0; i < 7; i++) {
            while (alice.getCartesEnMain().size() < 6) {
                if (partie.getJoueurActuel() == alice) {
                    partie.piocherCarteAveugle();
                    if (partie.getEtatTour() == EtatTour.PIOCHE_DEUXIEME_CARTE) {
                        partie.piocherCarteAveugle();
                    }
                } else {
                    partie.piocherCarteAveugle();
                    if (partie.getEtatTour() == EtatTour.PIOCHE_DEUXIEME_CARTE) {
                        partie.piocherCarteAveugle();
                    }
                }
            }
            if (partie.getJoueurActuel() != alice) {
                partie.piocherCarteAveugle();
                partie.piocherCarteAveugle();
            }
            List<CarteTransport> paiement = new ArrayList<>(alice.getCartesEnMain().subList(0, 6));
            verifier(partie.revendiquerRoute(liaisons.get(i), paiement), "Alice prend la liaison L" + i + "-L" + (i + 1));
        }

        // Alice pioche pour prendre la liaison de 1 qui l'amène à 2 pions restants
        while (alice.getCartesEnMain().isEmpty() || partie.getJoueurActuel() != alice) {
            partie.piocherCarteAveugle();
            if (partie.getEtatTour() == EtatTour.PIOCHE_DEUXIEME_CARTE) {
                partie.piocherCarteAveugle();
            }
        }
        verifier(partie.revendiquerRoute(declencheur, Collections.singletonList(alice.getCartesEnMain().get(0))),
                "Alice tombe à 2 pions restants et déclenche le dernier tour");
        verifier(alice.getNbPionsRestants() == 2, "Il reste bien 2 pions à Alice");
        verifier(partie.isEstDernierTour() && partie.getNbToursRestants() == 2,
                "Dernier tour enclenché : 2 tours restants (Bob puis Alice)");

        // Dernier tour de Bob
        verifier(partie.getJoueurActuel().getPseudo().equals("Bob"), "C'est le dernier tour de Bob");
        partie.piocherCarteAveugle();
        partie.piocherCarteAveugle();
        verifier(partie.getEtatPartie() == EtatPartie.EN_COURS && partie.getJoueurActuel() == alice,
                "Après Bob, Alice joue bien son dernier tour !");

        // Dernier tour d'Alice (elle a encore 2 pions)
        partie.piocherCarteAveugle();
        partie.piocherCarteAveugle();
        verifier(partie.getEtatPartie() == EtatPartie.TERMINEE && partie.getEtatTour() == EtatTour.PARTIE_TERMINEE,
                "Après le dernier tour d'Alice, la partie est TERMINEE");

        // Affichage du classement final via ResultatJoueur
        System.out.println("Classement final calculé par le Modèle :");
        List<ResultatJoueur> resultats = partie.getResultatsFinaux();
        for (ResultatJoueur r : resultats) {
            System.out.println("  " + r);
        }
        verifier(resultats.get(0).getJoueur() == alice && resultats.get(0).isEstVainqueur(),
                "Alice est déclarée vainqueur");
        verifier(resultats.get(0).getLongueurPlusLongChemin() == 43 && resultats.get(0).aBonusCheminLePlusLong(),
                "Chemin le plus long d'Alice = 43 pions (+10 pts)");
    }
}
